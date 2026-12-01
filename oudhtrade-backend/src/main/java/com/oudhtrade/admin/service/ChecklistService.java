package com.oudhtrade.admin.service;

import com.oudhtrade.admin.dto.request.DraftRequest;
import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.dto.response.FilterOptionsResponse;
import java.util.List;
import java.util.UUID;

public interface ChecklistService {
    List<ChecklistResponse> findAll(String country, String roleCategory, String condition, String region);
    ChecklistResponse findById(UUID id);
    ChecklistResponse saveDraft(UUID id, DraftRequest request);
    ChecklistResponse deleteDraft(UUID id);
    ChecklistResponse approve(UUID id);
    FilterOptionsResponse getFilterOptions();
}
