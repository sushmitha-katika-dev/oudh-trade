package com.oudhtrade.admin.controller;

import com.oudhtrade.admin.dto.response.FilterOptionsResponse;
import com.oudhtrade.admin.service.ChecklistService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/filters")
public class FilterController {
    private final ChecklistService checklistService;

    public FilterController(ChecklistService checklistService) {
        this.checklistService = checklistService;
    }

    @GetMapping
    public FilterOptionsResponse getFilters() {
        return checklistService.getFilterOptions();
    }
}
