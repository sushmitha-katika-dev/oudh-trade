package com.oudhtrade.repository;

import com.oudhtrade.entity.AuditLog;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    @Query("""
        SELECT a FROM AuditLog a
        WHERE (:checklistId IS NULL OR a.checklistId = :checklistId)
          AND (:action IS NULL OR :action = '' OR UPPER(a.action) = UPPER(:action))
          AND (:search IS NULL OR :search = ''
               OR LOWER(a.actorName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.action) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.changesSummary) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY a.createdAt DESC
        """)
    Page<AuditLog> searchAuditLogs(
            @Param("checklistId") UUID checklistId,
            @Param("action") String action,
            @Param("search") String search,
            Pageable pageable);
}
