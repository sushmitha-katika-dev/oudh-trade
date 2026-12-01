package com.oudhtrade.dto.response;

import com.oudhtrade.enums.ApprovalStatus;
import com.oudhtrade.enums.VersionStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChecklistVersionResponse(
        UUID id,
        UUID checklistId,
        String countryName,
        String roleName,
        String regionName,
        String conditionName,
        int versionNumber,
        VersionStatus status,
        String changeSummary,
        int affectedCasesCount,
        UUID previousVersionId,
        String createdByName,
        Instant createdAt,
        String submittedByName,
        Instant submittedAt,
        String publishedByName,
        Instant publishedAt,
        String publishedDisplay,
        ApprovalStatus approvalDecision,
        String approvalComments,
        String reviewerName,
        Instant reviewedAt,
        List<DocumentResponse> documents
) {
}
