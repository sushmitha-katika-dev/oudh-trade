package com.oudhtrade.admin.service.impl;

import com.oudhtrade.admin.dto.response.HistoryResponse;
import com.oudhtrade.admin.entity.HistoryEntry;
import com.oudhtrade.admin.mapper.HistoryMapper;
import com.oudhtrade.admin.repository.HistoryRepository;
import com.oudhtrade.admin.service.HistoryService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistoryServiceImpl implements HistoryService {
    private final HistoryRepository historyRepository;
    private final HistoryMapper historyMapper;

    public HistoryServiceImpl(
            HistoryRepository historyRepository,
            HistoryMapper historyMapper) {
        this.historyRepository = historyRepository;
        this.historyMapper = historyMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoryResponse> findAll() {
        return historyRepository.findAllByOrderByOccurredAtDesc().stream().map(historyMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void record(String actor, String message) {
        historyRepository.save(new HistoryEntry(Instant.now(), actor, message));
    }
}
