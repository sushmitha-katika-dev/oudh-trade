package com.oudhtrade.service.impl;

import com.oudhtrade.dto.response.AuditLogResponse;
import com.oudhtrade.dto.response.PagedResponse;
import com.oudhtrade.entity.AuditLog;
import com.oudhtrade.entity.User;
import com.oudhtrade.repository.AuditLogRepository;
import com.oudhtrade.service.AuditService;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public void record(
            String entityType,
            UUID entityId,
            UUID checklistId,
            User actor,
            String action,
            Integer previousVersion,
            Integer newVersion,
            String changesSummary) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setChecklistId(checklistId);
        log.setActor(actor);
        log.setActorName(actor != null ? actor.getFullName() : "System");
        log.setAction(action);
        log.setPreviousVersion(previousVersion);
        log.setNewVersion(newVersion);
        log.setChangesSummary(changesSummary);
        auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AuditLogResponse> searchAuditLogs(
            UUID checklistId,
            String action,
            String search,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<AuditLogResponse> results = auditLogRepository
                .searchAuditLogs(checklistId, action, search, pageable)
                .map(this::toResponse);
        return PagedResponse.from(results);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getEntityType(),
                log.getEntityId(),
                log.getChecklistId(),
                log.getActorName(),
                log.getAction(),
                log.getPreviousVersion(),
                log.getNewVersion(),
                log.getChangesSummary(),
                log.getCreatedAt());
    }
}
