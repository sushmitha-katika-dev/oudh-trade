package com.oudhtrade.service;

import com.oudhtrade.dto.request.ChecklistRequest;
import com.oudhtrade.dto.response.ChecklistDetailResponse;
import com.oudhtrade.dto.response.ChecklistResponse;
import com.oudhtrade.dto.response.ImpactPreviewResponse;
import com.oudhtrade.dto.response.PagedResponse;
import java.util.UUID;

public interface ChecklistService {
    PagedResponse<ChecklistResponse> listChecklists(
            String country,
            String role,
            String condition,
            String region,
            String status,
            String search,
            int page,
            int size);

    ChecklistDetailResponse getChecklistDetail(UUID id);
    ChecklistDetailResponse createChecklist(ChecklistRequest request);
    ChecklistDetailResponse updateChecklist(UUID id, ChecklistRequest request);
    void deleteChecklist(UUID id);
    ImpactPreviewResponse previewImpact(UUID id);
}
