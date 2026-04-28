package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.dto.ApprovalHistoryDTO;
import com.formflow.entity.ApprovalHistory;
import com.formflow.entity.User;
import com.formflow.entity.WorkflowTask;
import com.formflow.repository.ApprovalHistoryRepository;
import com.formflow.repository.UserRepository;
import com.formflow.service.WorkflowTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/tasks")
public class WorkflowTaskController {

    @Autowired
    private WorkflowTaskService workflowTaskService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApprovalHistoryRepository approvalHistoryRepository;

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<WorkflowTask>>> getPendingTasks(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<WorkflowTask> tasks = workflowTaskService.findPendingByAssignee(user);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @GetMapping("/pending/page")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPendingTasksPage(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<WorkflowTask> taskPage = workflowTaskService.findPendingByAssignee(user, pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", taskPage.getContent());
        result.put("totalElements", taskPage.getTotalElements());
        result.put("totalPages", taskPage.getTotalPages());
        result.put("currentPage", taskPage.getNumber());
        result.put("pageSize", taskPage.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/completed")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<WorkflowTask>>> getCompletedTasks(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<WorkflowTask> tasks = workflowTaskService.findCompletedByAssignee(user);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @GetMapping("/completed/page")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCompletedTasksPage(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<WorkflowTask> taskPage = workflowTaskService.findCompletedByAssignee(user, pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", taskPage.getContent());
        result.put("totalElements", taskPage.getTotalElements());
        result.put("totalPages", taskPage.getTotalPages());
        result.put("currentPage", taskPage.getNumber());
        result.put("pageSize", taskPage.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowTask>> getById(@PathVariable Long id) {
        return workflowTaskService.findById(id)
            .map(task -> ResponseEntity.ok(ApiResponse.success(task)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/count/pending")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Long>> countPendingTasks(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Long count = workflowTaskService.countPendingTasks(user.getId());
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @PostMapping("/{id}/claim")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowTask>> claimTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            WorkflowTask task = workflowTaskService.claimTask(id, user);
            return ResponseEntity.ok(ApiResponse.success("认领成功", task));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowTask>> approve(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String comment = body != null ? body.get("comment") : null;
            WorkflowTask task = workflowTaskService.approve(id, user, comment);
            return ResponseEntity.ok(ApiResponse.success("审批通过", task));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowTask>> reject(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String comment = body != null ? body.get("comment") : null;
            WorkflowTask task = workflowTaskService.reject(id, user, comment);
            return ResponseEntity.ok(ApiResponse.success("审批拒绝", task));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/transfer")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowTask>> transfer(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Long targetUserId = body.get("targetUserId") != null 
                ? ((Number) body.get("targetUserId")).longValue() 
                : null;
            
            if (targetUserId == null) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("请指定目标用户", 400));
            }
            
            User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("目标用户不存在"));
            
            String comment = body.get("comment") != null ? body.get("comment").toString() : null;
            
            WorkflowTask task = workflowTaskService.transfer(id, currentUser, targetUser, comment);
            return ResponseEntity.ok(ApiResponse.success("转办成功", task));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @GetMapping("/history/{workflowInstanceId}")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<List<ApprovalHistoryDTO>>> getApprovalHistoryByInstanceId(
            @PathVariable Long workflowInstanceId) {
        List<ApprovalHistory> histories = approvalHistoryRepository.findByInstanceIdOrderBySequence(workflowInstanceId);
        List<ApprovalHistoryDTO> historyDTOs = histories.stream()
            .map(ApprovalHistoryDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(historyDTOs));
    }

    @GetMapping("/{taskId}/history")
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<List<ApprovalHistoryDTO>>> getApprovalHistoryByTaskId(
            @PathVariable Long taskId) {
        return workflowTaskService.findById(taskId)
            .map(task -> {
                if (task.getWorkflowInstance() != null) {
                    List<ApprovalHistory> histories = approvalHistoryRepository
                        .findByInstanceIdOrderBySequence(task.getWorkflowInstance().getId());
                    List<ApprovalHistoryDTO> historyDTOs = histories.stream()
                        .map(ApprovalHistoryDTO::fromEntity)
                        .collect(Collectors.toList());
                    return ResponseEntity.ok(ApiResponse.success(historyDTOs));
                }
                return ResponseEntity.ok(ApiResponse.success(List.of()));
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
