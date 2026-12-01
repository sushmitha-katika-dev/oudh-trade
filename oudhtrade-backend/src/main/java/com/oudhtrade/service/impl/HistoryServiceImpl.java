package com.oudhtrade.service.impl;

import com.oudhtrade.dto.response.ChecklistVersionResponse;
import com.oudhtrade.dto.response.ImpactPreviewResponse;
import com.oudhtrade.dto.response.PagedResponse;
import com.oudhtrade.dto.response.VersionCompareResponse;
import com.oudhtrade.entity.ChecklistDocument;
import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.enums.VersionStatus;
import com.oudhtrade.exception.ResourceNotFoundException;
import com.oudhtrade.repository.ChecklistDocumentRepository;
import com.oudhtrade.repository.ChecklistRepository;
import com.oudhtrade.repository.ChecklistVersionRepository;
import com.oudhtrade.service.HistoryService;
import com.oudhtrade.util.ValidationUtil;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistoryServiceImpl implements HistoryService {

    private final ChecklistRepository checklistRepository;
    private final ChecklistVersionRepository versionRepository;
    private final ChecklistDocumentRepository checklistDocumentRepository;
    private final ChecklistSupport checklistSupport;

    public HistoryServiceImpl(
            ChecklistRepository checklistRepository,
            ChecklistVersionRepository versionRepository,
            ChecklistDocumentRepository checklistDocumentRepository,
            ChecklistSupport checklistSupport) {
        this.checklistRepository = checklistRepository;
        this.versionRepository = versionRepository;
        this.checklistDocumentRepository = checklistDocumentRepository;
        this.checklistSupport = checklistSupport;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChecklistVersionResponse> getChecklistHistory(UUID checklistId) {
        if (!checklistRepository.existsById(checklistId)) {
            throw new ResourceNotFoundException("Checklist not found: " + checklistId);
        }
        return versionRepository.findByChecklistIdOrderByVersionNumberDesc(checklistId)
                .stream()
                .map(checklistSupport::buildVersionResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChecklistVersionResponse getVersionDetail(UUID checklistId, UUID versionId) {
        ChecklistVersion version = versionRepository.findByIdAndChecklistIdWithDetails(versionId, checklistId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist version not found: " + versionId));
        return checklistSupport.buildVersionResponse(version);
    }

    @Override
    @Transactional(readOnly = true)
    public VersionCompareResponse compareVersions(UUID checklistId, UUID leftVersionId, UUID rightVersionId) {
        ChecklistVersion left = versionRepository.findByIdAndChecklistIdWithDetails(leftVersionId, checklistId)
                .orElseThrow(() -> new ResourceNotFoundException("Left version not found: " + leftVersionId));
        ChecklistVersion right = versionRepository.findByIdAndChecklistIdWithDetails(rightVersionId, checklistId)
                .orElseThrow(() -> new ResourceNotFoundException("Right version not found: " + rightVersionId));

        List<ChecklistDocument> leftDocs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(left.getId());
        List<ChecklistDocument> rightDocs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(right.getId());

        List<ImpactPreviewResponse.DocumentDiffItem> diffs = checklistSupport.computeDocumentDiffs(leftDocs, rightDocs);
        return new VersionCompareResponse(
                checklistSupport.buildVersionResponse(left),
                checklistSupport.buildVersionResponse(right),
                diffs);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ChecklistVersionResponse> listAllHistory(
            String country,
            String role,
            String status,
            String search,
            int page,
            int size) {
        VersionStatus versionStatus = null;
        if (!ValidationUtil.isAllFilter(status, "all statuses")) {
            versionStatus = VersionStatus.valueOf(status.trim().toUpperCase().replace(' ', '_'));
        }
        String normalizedCountry = ValidationUtil.isAllFilter(country, "all countries") ? null : country.trim();
        String normalizedRole = ValidationUtil.isAllFilter(role, "all roles") ? null : role.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));

        Page<ChecklistVersionResponse> pageData = versionRepository
                .findAllHistoryVersions(normalizedCountry, normalizedRole, versionStatus, search, pageable)
                .map(checklistSupport::buildVersionResponse);
        return PagedResponse.from(pageData);
    }
}
