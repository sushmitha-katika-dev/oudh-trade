package com.oudhtrade.dto.response;

import com.oudhtrade.enums.DocumentStatus;
import java.time.Instant;
import java.util.UUID;

public record DocumentTypeResponse(
        UUID id,
        String code,
        String name,
        String category,
        String description,
        String supportedFormats,
        int defaultMaxFileSizeMb,
        boolean defaultExpiryRequired,
        DocumentStatus status,
        boolean active,
        boolean inUse,
        Instant createdAt,
        Instant updatedAt
) {
}
