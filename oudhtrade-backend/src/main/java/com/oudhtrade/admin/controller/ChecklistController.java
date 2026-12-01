package com.oudhtrade.admin.controller;

import com.oudhtrade.admin.dto.request.DraftRequest;
import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.service.ChecklistService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checklists")
public class ChecklistController {
    private final ChecklistService checklistService;

    public ChecklistController(ChecklistService checklistService) {
        this.checklistService = checklistService;
    }

    @GetMapping
    public List<ChecklistResponse> findAll(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String country,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String roleCategory,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String condition,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String region) {
        return checklistService.findAll(country, roleCategory, condition, region);
    }

    @GetMapping("/{id}")
    public ChecklistResponse findById(@PathVariable UUID id) {
        return checklistService.findById(id);
    }

    @PutMapping("/{id}/draft")
    public ChecklistResponse saveDraft(@PathVariable UUID id, @Valid @RequestBody DraftRequest request) {
        return checklistService.saveDraft(id, request);
    }

    @DeleteMapping("/{id}/draft")
    public ChecklistResponse deleteDraft(@PathVariable UUID id) {
        return checklistService.deleteDraft(id);
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/approve")
    public ChecklistResponse approve(@PathVariable UUID id) {
        return checklistService.approve(id);
    }
}
