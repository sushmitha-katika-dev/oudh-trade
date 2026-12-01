package com.oudhtrade.service;

import com.oudhtrade.dto.response.AuditLogResponse;
import com.oudhtrade.dto.response.PagedResponse;
import com.oudhtrade.entity.User;
import java.util.UUID;

public interface AuditService {
    void record(
            String entityType,
            UUID entityId,
            UUID checklistId,
            User actor,
            String action,
            Integer previousVersion,
            Integer newVersion,
            String changesSummary);

    PagedResponse<AuditLogResponse> searchAuditLogs(
            UUID checklistId,
            String action,
            String search,
            int page,
            int size);
}
