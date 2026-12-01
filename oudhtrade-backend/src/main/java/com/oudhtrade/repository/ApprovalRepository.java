package com.oudhtrade.repository;

import com.oudhtrade.entity.Approval;
import com.oudhtrade.enums.ApprovalStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApprovalRepository extends JpaRepository<Approval, UUID> {

    Optional<Approval> findFirstByChecklistVersionIdAndDecisionOrderByRequestedAtDesc(
            UUID checklistVersionId,
            ApprovalStatus decision);

    Optional<Approval> findFirstByChecklistVersionIdOrderByRequestedAtDesc(UUID checklistVersionId);

    @Query("""
        SELECT a FROM Approval a
        LEFT JOIN FETCH a.requestedBy
        LEFT JOIN FETCH a.reviewer
        WHERE a.checklist.id = :checklistId
        ORDER BY a.requestedAt DESC
        """)
    List<Approval> findByChecklistIdOrderByRequestedAtDesc(@Param("checklistId") UUID checklistId);
}
