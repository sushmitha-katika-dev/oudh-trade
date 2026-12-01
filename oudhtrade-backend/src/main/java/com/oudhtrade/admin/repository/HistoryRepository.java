package com.oudhtrade.admin.repository;

import com.oudhtrade.admin.entity.HistoryEntry;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoryRepository extends JpaRepository<HistoryEntry, UUID> {
    List<HistoryEntry> findAllByOrderByOccurredAtDesc();
}
