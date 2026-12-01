package com.oudhtrade.dto.response;

import com.oudhtrade.enums.ChecklistStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChecklistDetailResponse(
        UUID id,
        UUID countryId,
        String countryName,
        boolean countryFallback,
        UUID roleId,
        String roleName,
        String roleCategory,
        UUID regionId,
        String regionName,
        UUID conditionId,
        String conditionName,
        ChecklistStatus status,
        String statusLabel,
        int openCasesOnOlderVersions,
        String openCasesDisplay,
        ChecklistVersionResponse currentPublishedVersion,
        ChecklistVersionResponse activeDraftVersion,
        List<DocumentResponse> effectiveDocuments,
        List<ApprovalResponse> approvals,
        int versionCount,
        Instant createdAt,
        Instant updatedAt
) {
}
