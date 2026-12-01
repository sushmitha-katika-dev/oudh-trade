package com.oudhtrade.service;

import com.oudhtrade.dto.request.ApprovalRequest;
import com.oudhtrade.dto.response.ChecklistDetailResponse;
import java.util.UUID;

public interface ApprovalService {
    ChecklistDetailResponse submitForApproval(UUID checklistId, ApprovalRequest request);
    ChecklistDetailResponse approveChecklist(UUID checklistId, ApprovalRequest request);
    ChecklistDetailResponse rejectChecklist(UUID checklistId, ApprovalRequest request);
    ChecklistDetailResponse publishChecklist(UUID checklistId);
}
