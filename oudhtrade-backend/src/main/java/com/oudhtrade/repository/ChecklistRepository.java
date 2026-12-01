package com.oudhtrade.repository;

import com.oudhtrade.entity.Checklist;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChecklistRepository extends JpaRepository<Checklist, UUID>, JpaSpecificationExecutor<Checklist> {

    @Query("""
        SELECT c FROM Checklist c
        LEFT JOIN FETCH c.country
        LEFT JOIN FETCH c.role
        LEFT JOIN FETCH c.region
        LEFT JOIN FETCH c.condition
        LEFT JOIN FETCH c.currentPublishedVersion cpv
        LEFT JOIN FETCH cpv.publishedBy
        LEFT JOIN FETCH c.activeDraftVersion adv
        LEFT JOIN FETCH adv.createdBy
        LEFT JOIN FETCH adv.submittedBy
        WHERE c.id = :id AND c.deleted = FALSE
        """)
    Optional<Checklist> findActiveByIdWithDetails(@Param("id") UUID id);

    @Query("""
        SELECT COUNT(c) > 0 FROM Checklist c
        WHERE c.deleted = FALSE
          AND c.country.id = :countryId
          AND c.role.id = :roleId
          AND ((:regionId IS NULL AND c.region IS NULL) OR c.region.id = :regionId)
          AND ((:conditionId IS NULL AND c.condition IS NULL) OR c.condition.id = :conditionId)
          AND (:excludeId IS NULL OR c.id <> :excludeId)
        """)
    boolean existsDuplicateScope(
            @Param("countryId") UUID countryId,
            @Param("roleId") UUID roleId,
            @Param("regionId") UUID regionId,
            @Param("conditionId") UUID conditionId,
            @Param("excludeId") UUID excludeId);
}
