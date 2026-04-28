package com.formflow.dto;

import com.formflow.entity.ApprovalHistory;
import com.formflow.enums.ApprovalAction;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApprovalHistoryDTO {
    private Long id;
    private Long workflowInstanceId;
    private Long nodeId;
    private String nodeName;
    private UserDTO approver;
    private ApprovalAction action;
    private String comment;
    private LocalDateTime actionTime;
    private Integer sequence;

    public static ApprovalHistoryDTO fromEntity(ApprovalHistory history) {
        if (history == null) return null;
        
        ApprovalHistoryDTO dto = new ApprovalHistoryDTO();
        dto.setId(history.getId());
        dto.setNodeId(history.getNodeId());
        dto.setNodeName(history.getNodeName());
        dto.setAction(history.getAction());
        dto.setComment(history.getComment());
        dto.setActionTime(history.getActionTime());
        dto.setSequence(history.getSequence());
        
        if (history.getWorkflowInstance() != null) {
            dto.setWorkflowInstanceId(history.getWorkflowInstance().getId());
        }
        
        if (history.getApprover() != null) {
            dto.setApprover(UserDTO.fromEntity(history.getApprover()));
        }
        
        return dto;
    }
}
