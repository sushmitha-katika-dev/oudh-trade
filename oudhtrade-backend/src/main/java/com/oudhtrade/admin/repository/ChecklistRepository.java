package com.oudhtrade.admin.repository;

import com.oudhtrade.admin.entity.Checklist;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChecklistRepository extends JpaRepository<Checklist, UUID>, JpaSpecificationExecutor<Checklist> {
    @Override
    @EntityGraph(attributePaths = {"documents", "draftDocuments"})
    Optional<Checklist> findById(UUID id);

    @EntityGraph(attributePaths = {"documents", "draftDocuments"})
    java.util.List<Checklist> findAll();
}
