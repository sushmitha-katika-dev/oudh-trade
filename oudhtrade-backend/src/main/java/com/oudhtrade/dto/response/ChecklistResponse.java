package com.oudhtrade.dto.response;

import com.oudhtrade.enums.ChecklistStatus;
import com.oudhtrade.enums.VersionStatus;
import java.time.Instant;
import java.util.UUID;

public record ChecklistResponse(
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
        Integer publishedVersionNumber,
        Integer activeDraftVersionNumber,
        VersionStatus activeDraftStatus,
        String activeDraftAuthorName,
        Instant lastPublishedAt,
        String lastPublishedDisplay,
        int openCasesOnOlderVersions,
        String openCasesDisplay,
        int requiredCount,
        int optionalCount,
        boolean hasPendingDraft,
        Instant updatedAt
) {
}
