package com.oudhtrade.repository;

import com.oudhtrade.entity.DocumentType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, UUID> {
    Optional<DocumentType> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);

    @Query("""
        SELECT d FROM DocumentType d
        WHERE (:category IS NULL OR :category = '' OR LOWER(d.category) = LOWER(:category))
          AND (:active IS NULL OR d.active = :active)
          AND (:search IS NULL OR :search = ''
               OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(COALESCE(d.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<DocumentType> searchDocumentTypes(
            @Param("category") String category,
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable);
}
