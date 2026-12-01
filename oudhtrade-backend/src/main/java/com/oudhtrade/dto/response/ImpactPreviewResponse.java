package com.oudhtrade.dto.response;

import java.util.List;
import java.util.UUID;

public record ImpactPreviewResponse(
        UUID checklistId,
        String countryName,
        String roleName,
        String regionName,
        String conditionName,
        int draftVersionNumber,
        Integer currentPublishedVersionNumber,
        int affectedOpenCases,
        long fallbackImpactedCount,
        String changeSummary,
        List<String> warnings,
        List<DocumentDiffItem> documentDiffs
) {
    public record DocumentDiffItem(
            String changeType,
            String documentName,
            Boolean previousRequired,
            Boolean newRequired,
            String details
    ) {}
}
