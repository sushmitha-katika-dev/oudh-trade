package com.oudhtrade.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        String entityType,
        UUID entityId,
        UUID checklistId,
        String actorName,
        String action,
        Integer previousVersion,
        Integer newVersion,
        String changesSummary,
        Instant createdAt
) {
}
