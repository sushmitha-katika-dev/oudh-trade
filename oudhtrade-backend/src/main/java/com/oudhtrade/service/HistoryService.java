package com.oudhtrade.service;

import com.oudhtrade.dto.response.ChecklistVersionResponse;
import com.oudhtrade.dto.response.PagedResponse;
import com.oudhtrade.dto.response.VersionCompareResponse;
import java.util.List;
import java.util.UUID;

public interface HistoryService {
    List<ChecklistVersionResponse> getChecklistHistory(UUID checklistId);
    ChecklistVersionResponse getVersionDetail(UUID checklistId, UUID versionId);
    VersionCompareResponse compareVersions(UUID checklistId, UUID leftVersionId, UUID rightVersionId);
    PagedResponse<ChecklistVersionResponse> listAllHistory(
            String country,
            String role,
            String status,
            String search,
            int page,
            int size);
}
