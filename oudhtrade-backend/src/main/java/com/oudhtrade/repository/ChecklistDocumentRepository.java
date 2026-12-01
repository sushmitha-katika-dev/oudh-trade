package com.oudhtrade.repository;

import com.oudhtrade.entity.ChecklistDocument;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChecklistDocumentRepository extends JpaRepository<ChecklistDocument, UUID> {
    @Query("""
        SELECT d FROM ChecklistDocument d
        JOIN FETCH d.documentType
        LEFT JOIN FETCH d.applicableCountry
        LEFT JOIN FETCH d.applicableRole
        WHERE d.checklistVersion.id = :versionId
        ORDER BY d.displayOrder ASC
        """)
    List<ChecklistDocument> findByChecklistVersionIdWithDetails(@Param("versionId") UUID versionId);

    boolean existsByDocumentTypeId(UUID documentTypeId);
}
