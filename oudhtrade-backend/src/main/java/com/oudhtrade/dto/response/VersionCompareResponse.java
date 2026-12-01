package com.oudhtrade.dto.response;

import java.util.List;

public record VersionCompareResponse(
        ChecklistVersionResponse leftVersion,
        ChecklistVersionResponse rightVersion,
        List<ImpactPreviewResponse.DocumentDiffItem> diffs
) {
}
