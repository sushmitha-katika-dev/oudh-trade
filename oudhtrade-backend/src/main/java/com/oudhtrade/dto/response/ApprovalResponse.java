package com.oudhtrade.dto.response;

import com.oudhtrade.enums.ApprovalStatus;
import java.time.Instant;
import java.util.UUID;

public record ApprovalResponse(
        UUID id,
        UUID checklistId,
        int versionNumber,
        String requestedByName,
        Instant requestedAt,
        String reviewerName,
        Instant reviewedAt,
        ApprovalStatus decision,
        String comments
) {
}
