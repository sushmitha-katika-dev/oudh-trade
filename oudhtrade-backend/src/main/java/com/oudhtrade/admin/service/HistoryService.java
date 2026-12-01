package com.oudhtrade.admin.service;

import com.oudhtrade.admin.dto.response.HistoryResponse;
import java.util.List;
import java.util.UUID;

public interface HistoryService {
    List<HistoryResponse> findAll();
    void record(String actor, String message);
}
