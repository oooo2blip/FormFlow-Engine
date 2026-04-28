package com.formflow.service;

import com.formflow.entity.*;
import com.formflow.enums.ApprovalAction;
import com.formflow.enums.WorkflowStatus;
import com.formflow.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class WorkflowService {

    @Autowired
    private WorkflowDefinitionRepository workflowDefinitionRepository;

    @Autowired
    private WorkflowInstanceRepository workflowInstanceRepository;

    @Autowired
    private WorkflowTaskRepository workflowTaskRepository;

    @Autowired
    private ApprovalHistoryRepository approvalHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private RoleRepository roleRepository;

    public WorkflowInstance startProcess(WorkflowDefinition definition, User submitter, Map<String, Object> formData) {
        WorkflowInstance instance = new WorkflowInstance();
        instance.setDefinition(definition);
        instance.setInstanceNo(generateInstanceNo());
        instance.setSubmitter(submitter);
        instance.setStatus(WorkflowStatus.IN_PROGRESS);
        instance.setStartTime(LocalDateTime.now());
        
        WorkflowInstance savedInstance = workflowInstanceRepository.save(instance);
        
        Map<String, Object> startNode = findStartNode(definition);
        if (startNode != null) {
            Long startNodeId = ((Number) startNode.get("id")).longValue();
            savedInstance.setCurrentNodeId(startNodeId);
            savedInstance = workflowInstanceRepository.save(savedInstance);
            
            advanceToNextNode(savedInstance, startNode, formData);
        }
        
        return savedInstance;
    }

    public WorkflowTask completeTask(Long taskId, User approver, ApprovalAction action, String comment) {
        WorkflowTask task = workflowTaskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        if (task.getStatus() != WorkflowStatus.PENDING) {
            throw new RuntimeException("任务状态不允许操作");
        }
        
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(approver.getId())) {
            throw new RuntimeException("无权操作此任务");
        }
        
        task.setStatus(WorkflowStatus.COMPLETED);
        task.setAction(action);
        task.setComment(comment);
        task.setCompleteTime(LocalDateTime.now());
        
        WorkflowTask savedTask = workflowTaskRepository.save(task);
        
        recordApprovalHistory(task.getWorkflowInstance(), task, approver, action, comment);
        
        WorkflowInstance instance = task.getWorkflowInstance();
        
        if (action == ApprovalAction.REJECT) {
            rejectProcess(instance, "审批人 " + approver.getRealName() + " 拒绝了申请");
        } else {
            WorkflowDefinition definition = instance.getDefinition();
            Map<String, Object> currentNode = findNodeById(definition, instance.getCurrentNodeId());
            
            if (currentNode != null) {
                advanceToNextNode(instance, currentNode, instance.getFormInstance() != null ? instance.getFormInstance().getFormData() : null);
            }
        }
        
        return savedTask;
    }

    public void cancelProcess(Long instanceId) {
        WorkflowInstance instance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new RuntimeException("流程实例不存在"));
        
        if (instance.getStatus() == WorkflowStatus.COMPLETED || 
            instance.getStatus() == WorkflowStatus.CANCELLED ||
            instance.getStatus() == WorkflowStatus.REJECTED) {
            throw new RuntimeException("当前状态无法取消");
        }
        
        instance.setStatus(WorkflowStatus.CANCELLED);
        instance.setEndTime(LocalDateTime.now());
        workflowInstanceRepository.save(instance);
        
        List<WorkflowTask> pendingTasks = workflowTaskRepository.findPendingTasksByInstanceId(instanceId);
        for (WorkflowTask task : pendingTasks) {
            task.setStatus(WorkflowStatus.CANCELLED);
            workflowTaskRepository.save(task);
        }
    }

    private Map<String, Object> findStartNode(WorkflowDefinition definition) {
        List<Map<String, Object>> nodes = definition.getNodes();
        if (nodes == null) return null;
        
        return nodes.stream()
            .filter(node -> "START".equals(node.get("type")))
            .findFirst()
            .orElse(nodes.stream().findFirst().orElse(null));
    }

    private Map<String, Object> findNodeById(WorkflowDefinition definition, Long nodeId) {
        List<Map<String, Object>> nodes = definition.getNodes();
        if (nodes == null) return null;
        
        return nodes.stream()
            .filter(node -> Objects.equals(((Number) node.get("id")).longValue(), nodeId))
            .findFirst()
            .orElse(null);
    }

    private void advanceToNextNode(WorkflowInstance instance, Map<String, Object> currentNode, Map<String, Object> formData) {
        WorkflowDefinition definition = instance.getDefinition();
        List<Map<String, Object>> edges = definition.getEdges();
        
        if (edges == null || edges.isEmpty()) {
            completeProcess(instance);
            return;
        }
        
        String currentNodeId = String.valueOf(currentNode.get("id"));
        
        List<Map<String, Object>> outgoingEdges = edges.stream()
            .filter(edge -> Objects.equals(String.valueOf(edge.get("source")), currentNodeId))
            .toList();
        
        if (outgoingEdges.isEmpty()) {
            completeProcess(instance);
            return;
        }
        
        Map<String, Object> nextEdge = selectNextEdge(outgoingEdges, formData);
        if (nextEdge == null) {
            throw new RuntimeException("无法找到下一个节点");
        }
        
        Long targetNodeId = ((Number) nextEdge.get("target")).longValue();
        Map<String, Object> nextNode = findNodeById(definition, targetNodeId);
        
        if (nextNode == null) {
            throw new RuntimeException("目标节点不存在");
        }
        
        instance.setCurrentNodeId(targetNodeId);
        workflowInstanceRepository.save(instance);
        
        if ("END".equals(nextNode.get("type"))) {
            completeProcess(instance);
        } else if ("APPROVAL".equals(nextNode.get("type"))) {
            createApprovalTask(instance, nextNode);
        } else if ("CONDITION".equals(nextNode.get("type"))) {
            advanceToNextNode(instance, nextNode, formData);
        }
    }

    private Map<String, Object> selectNextEdge(List<Map<String, Object>> edges, Map<String, Object> formData) {
        for (Map<String, Object> edge : edges) {
            Object conditionObj = edge.get("condition");
            if (conditionObj == null) {
                return edge;
            }
            
            if (conditionObj instanceof Map condition) {
                String fieldId = (String) condition.get("fieldId");
                String operator = (String) condition.get("operator");
                Object value = condition.get("value");
                
                if (formData != null && formData.containsKey(fieldId)) {
                    Object formValue = formData.get(fieldId);
                    if (evaluateCondition(formValue, operator, value)) {
                        return edge;
                    }
                }
            }
        }
        
        return edges.stream()
            .filter(edge -> edge.get("condition") == null)
            .findFirst()
            .orElse(edges.isEmpty() ? null : edges.get(0));
    }

    private boolean evaluateCondition(Object formValue, String operator, Object conditionValue) {
        if (formValue == null || conditionValue == null) return false;
        
        try {
            double formNum = Double.parseDouble(formValue.toString());
            double conditionNum = Double.parseDouble(conditionValue.toString());
            
            return switch (operator) {
                case "==" -> Math.abs(formNum - conditionNum) < 0.0001;
                case "!=" -> Math.abs(formNum - conditionNum) >= 0.0001;
                case ">" -> formNum > conditionNum;
                case "<" -> formNum < conditionNum;
                case ">=" -> formNum >= conditionNum;
                case "<=" -> formNum <= conditionNum;
                default -> false;
            };
        } catch (NumberFormatException e) {
            String formStr = formValue.toString();
            String conditionStr = conditionValue.toString();
            
            return switch (operator) {
                case "==" -> Objects.equals(formStr, conditionStr);
                case "!=" -> !Objects.equals(formStr, conditionStr);
                default -> false;
            };
        }
    }

    private void createApprovalTask(WorkflowInstance instance, Map<String, Object> node) {
        WorkflowTask task = new WorkflowTask();
        task.setWorkflowInstance(instance);
        task.setTaskNo(generateTaskNo());
        task.setNodeId(((Number) node.get("id")).longValue());
        task.setNodeName((String) node.get("name"));
        task.setNodeType("APPROVAL");
        task.setSubmitter(instance.getSubmitter());
        task.setStatus(WorkflowStatus.PENDING);
        task.setPriority(0);
        
        User assignee = determineAssignee(instance, node);
        task.setAssignee(assignee);
        
        workflowTaskRepository.save(task);
        
        instance.setCurrentNodeId(((Number) node.get("id")).longValue());
        workflowInstanceRepository.save(instance);
    }

    private User determineAssignee(WorkflowInstance instance, Map<String, Object> node) {
        String assigneeType = (String) node.get("assigneeType");
        User submitter = instance.getSubmitter();
        
        return switch (assigneeType) {
            case "USER" -> {
                Object assigneeIdObj = node.get("assigneeId");
                if (assigneeIdObj != null) {
                    Long assigneeId = ((Number) assigneeIdObj).longValue();
                    yield userRepository.findById(assigneeId).orElse(null);
                }
                yield null;
            }
            case "DEPARTMENT_HEAD" -> {
                if (submitter.getDepartment() != null) {
                    Department dept = submitter.getDepartment();
                    yield userRepository.findAllApprovers().stream()
                        .filter(u -> u.getDepartment() != null && Objects.equals(u.getDepartment().getId(), dept.getId()))
                        .findFirst()
                        .orElse(null);
                }
                yield null;
            }
            default -> null;
        };
    }

    private void completeProcess(WorkflowInstance instance) {
        instance.setStatus(WorkflowStatus.COMPLETED);
        instance.setEndTime(LocalDateTime.now());
        workflowInstanceRepository.save(instance);
        
        List<WorkflowTask> pendingTasks = workflowTaskRepository.findPendingTasksByInstanceId(instance.getId());
        for (WorkflowTask task : pendingTasks) {
            task.setStatus(WorkflowStatus.COMPLETED);
            workflowTaskRepository.save(task);
        }
        
        if (instance.getFormInstance() != null) {
            instance.getFormInstance().setStatus(WorkflowStatus.COMPLETED);
            instance.getFormInstance().setCompletedAt(LocalDateTime.now());
        }
    }

    private void rejectProcess(WorkflowInstance instance, String reason) {
        instance.setStatus(WorkflowStatus.REJECTED);
        instance.setEndTime(LocalDateTime.now());
        workflowInstanceRepository.save(instance);
        
        List<WorkflowTask> pendingTasks = workflowTaskRepository.findPendingTasksByInstanceId(instance.getId());
        for (WorkflowTask task : pendingTasks) {
            task.setStatus(WorkflowStatus.REJECTED);
            workflowTaskRepository.save(task);
        }
        
        if (instance.getFormInstance() != null) {
            instance.getFormInstance().setStatus(WorkflowStatus.REJECTED);
        }
    }

    private void recordApprovalHistory(WorkflowInstance instance, WorkflowTask task, User approver, 
                                        ApprovalAction action, String comment) {
        ApprovalHistory history = new ApprovalHistory();
        history.setWorkflowInstance(instance);
        history.setNodeId(task.getNodeId());
        history.setNodeName(task.getNodeName());
        history.setApprover(approver);
        history.setAction(action);
        history.setComment(comment);
        history.setActionTime(LocalDateTime.now());
        
        Integer maxSequence = approvalHistoryRepository.findMaxSequenceByInstanceId(instance.getId());
        history.setSequence(maxSequence != null ? maxSequence + 1 : 1);
        
        approvalHistoryRepository.save(history);
    }

    private String generateInstanceNo() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomPart = String.format("%06d", (int) (Math.random() * 1000000));
        return "WF" + datePart + randomPart;
    }

    private String generateTaskNo() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomPart = String.format("%06d", (int) (Math.random() * 1000000));
        return "TK" + datePart + randomPart;
    }
}
