package com.oudhtrade.repository;

import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.enums.VersionStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChecklistVersionRepository extends JpaRepository<ChecklistVersion, UUID> {

    @Query("""
        SELECT v FROM ChecklistVersion v
        LEFT JOIN FETCH v.createdBy
        LEFT JOIN FETCH v.submittedBy
        LEFT JOIN FETCH v.publishedBy
        WHERE v.checklist.id = :checklistId
        ORDER BY v.versionNumber DESC
        """)
    List<ChecklistVersion> findByChecklistIdOrderByVersionNumberDesc(@Param("checklistId") UUID checklistId);

    @Query("""
        SELECT v FROM ChecklistVersion v
        JOIN FETCH v.checklist c
        JOIN FETCH c.country
        JOIN FETCH c.role
        LEFT JOIN FETCH c.region
        LEFT JOIN FETCH c.condition
        LEFT JOIN FETCH v.createdBy
        LEFT JOIN FETCH v.submittedBy
        LEFT JOIN FETCH v.publishedBy
        WHERE v.id = :versionId AND v.checklist.id = :checklistId
        """)
    Optional<ChecklistVersion> findByIdAndChecklistIdWithDetails(
            @Param("versionId") UUID versionId,
            @Param("checklistId") UUID checklistId);

    @Query("SELECT COALESCE(MAX(v.versionNumber), 0) FROM ChecklistVersion v WHERE v.checklist.id = :checklistId")
    int findMaxVersionNumber(@Param("checklistId") UUID checklistId);

    @Query(
        value = """
            SELECT v FROM ChecklistVersion v
            JOIN FETCH v.checklist c
            JOIN FETCH c.country
            JOIN FETCH c.role
            LEFT JOIN FETCH c.region
            LEFT JOIN FETCH c.condition
            LEFT JOIN FETCH v.createdBy
            LEFT JOIN FETCH v.submittedBy
            LEFT JOIN FETCH v.publishedBy
            WHERE c.deleted = FALSE
              AND (:country IS NULL OR :country = '' OR LOWER(c.country.name) = LOWER(:country))
              AND (:role IS NULL OR :role = '' OR LOWER(c.role.name) = LOWER(:role))
              AND (:status IS NULL OR v.status = :status)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(c.country.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.role.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.changeSummary, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY COALESCE(v.publishedAt, v.submittedAt, v.createdAt) DESC, v.versionNumber DESC
            """,
        countQuery = """
            SELECT COUNT(v) FROM ChecklistVersion v
            JOIN v.checklist c
            WHERE c.deleted = FALSE
              AND (:country IS NULL OR :country = '' OR LOWER(c.country.name) = LOWER(:country))
              AND (:role IS NULL OR :role = '' OR LOWER(c.role.name) = LOWER(:role))
              AND (:status IS NULL OR v.status = :status)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(c.country.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.role.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.changeSummary, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """
    )
    Page<ChecklistVersion> findAllHistoryVersions(
            @Param("country") String country,
            @Param("role") String role,
            @Param("status") VersionStatus status,
            @Param("search") String search,
            Pageable pageable);
}
