package com.oudhtrade.admin.dto.response;

import java.util.List;
import java.util.UUID;

public record ChecklistResponse(
        UUID id,
        String country,
        String role,
        String roleCategory,
        String condition,
        String region,
        String status,
        String statusLabel,
        String lastPublished,
        String openCases,
        List<String> documents,
        boolean hasDraft,
        boolean submitted,
        List<String> draftDocuments) {
}
