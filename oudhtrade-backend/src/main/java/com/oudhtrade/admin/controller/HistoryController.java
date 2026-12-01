package com.oudhtrade.admin.controller;

import com.oudhtrade.admin.dto.response.HistoryResponse;
import com.oudhtrade.admin.service.HistoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/history")
public class HistoryController {
    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public List<HistoryResponse> getHistory() {
        return historyService.findAll();
    }
}
