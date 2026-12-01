package com.oudhtrade.mapper;

import com.oudhtrade.dto.response.ApprovalResponse;
import com.oudhtrade.dto.response.ChecklistDetailResponse;
import com.oudhtrade.dto.response.ChecklistResponse;
import com.oudhtrade.dto.response.ChecklistVersionResponse;
import com.oudhtrade.dto.response.DocumentResponse;
import com.oudhtrade.entity.Approval;
import com.oudhtrade.entity.Checklist;
import com.oudhtrade.entity.ChecklistDocument;
import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.enums.ChecklistStatus;
import com.oudhtrade.enums.VersionStatus;
import com.oudhtrade.util.DateUtil;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ChecklistMapper {

    private final DocumentMapper documentMapper;

    public ChecklistMapper(DocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    public ChecklistResponse toSummaryResponse(Checklist entity, List<ChecklistDocument> activeDocs) {
        ChecklistVersion published = entity.getCurrentPublishedVersion();
        ChecklistVersion draft = entity.getActiveDraftVersion();

        Integer publishedVer = published != null ? published.getVersionNumber() : null;
        Integer draftVer = draft != null ? draft.getVersionNumber() : null;
        VersionStatus draftStatus = draft != null ? draft.getStatus() : null;
        String draftAuthor = draft != null && draft.getCreatedBy() != null ? draft.getCreatedBy().getFullName() : null;
        Instant lastPublishedAt = published != null ? published.getPublishedAt() : null;

        int reqCount = (int) activeDocs.stream().filter(ChecklistDocument::isRequired).count();
        int optCount = activeDocs.size() - reqCount;

        String statusLabel = resolveStatusLabel(entity.getStatus(), publishedVer);
        String openCasesDisplay = resolveOpenCasesDisplay(entity, draft, draftAuthor);

        return new ChecklistResponse(
                entity.getId(),
                entity.getCountry().getId(),
                entity.getCountry().getName(),
                entity.getCountry().isFallback(),
                entity.getRole().getId(),
                entity.getRole().getName(),
                entity.getRole().getCategory(),
                entity.getRegion() != null ? entity.getRegion().getId() : null,
                entity.getRegion() != null ? entity.getRegion().getName() : "All",
                entity.getCondition() != null ? entity.getCondition().getId() : null,
                entity.getCondition() != null ? entity.getCondition().getName() : "All conditions",
                entity.getStatus(),
                statusLabel,
                publishedVer,
                draftVer,
                draftStatus,
                draftAuthor,
                lastPublishedAt,
                lastPublishedAt != null ? DateUtil.formatIst(lastPublishedAt) : "—",
                entity.getOpenCasesOnOlderVersions(),
                openCasesDisplay,
                reqCount,
                optCount,
                draft != null,
                entity.getUpdatedAt());
    }

    public ChecklistVersionResponse toVersionResponse(
            ChecklistVersion version,
            Approval latestApproval,
            List<ChecklistDocument> documents) {
        Checklist checklist = version.getChecklist();
        List<DocumentResponse> docDtos = documents.stream()
                .map(documentMapper::toDocumentResponse)
                .toList();

        return new ChecklistVersionResponse(
                version.getId(),
                checklist.getId(),
                checklist.getCountry().getName(),
                checklist.getRole().getName(),
                checklist.getRegion() != null ? checklist.getRegion().getName() : "All",
                checklist.getCondition() != null ? checklist.getCondition().getName() : "All conditions",
                version.getVersionNumber(),
                version.getStatus(),
                version.getChangeSummary(),
                version.getAffectedCasesCount(),
                version.getPreviousVersion() != null ? version.getPreviousVersion().getId() : null,
                version.getCreatedBy() != null ? version.getCreatedBy().getFullName() : null,
                version.getCreatedAt(),
                version.getSubmittedBy() != null ? version.getSubmittedBy().getFullName() : null,
                version.getSubmittedAt(),
                version.getPublishedBy() != null ? version.getPublishedBy().getFullName() : null,
                version.getPublishedAt(),
                version.getPublishedAt() != null ? DateUtil.formatIst(version.getPublishedAt()) : "—",
                latestApproval != null ? latestApproval.getDecision() : null,
                latestApproval != null ? latestApproval.getComments() : null,
                latestApproval != null && latestApproval.getReviewer() != null
                        ? latestApproval.getReviewer().getFullName()
                        : null,
                latestApproval != null ? latestApproval.getReviewedAt() : null,
                docDtos);
    }

    public ApprovalResponse toApprovalResponse(Approval approval) {
        return new ApprovalResponse(
                approval.getId(),
                approval.getChecklist().getId(),
                approval.getChecklistVersion().getVersionNumber(),
                approval.getRequestedBy().getFullName(),
                approval.getRequestedAt(),
                approval.getReviewer() != null ? approval.getReviewer().getFullName() : null,
                approval.getReviewedAt(),
                approval.getDecision(),
                approval.getComments());
    }

    public ChecklistDetailResponse toDetailResponse(
            Checklist entity,
            ChecklistVersionResponse publishedDto,
            ChecklistVersionResponse draftDto,
            List<DocumentResponse> effectiveDocs,
            List<ApprovalResponse> approvals,
            int versionCount) {
        Integer publishedVer = publishedDto != null ? publishedDto.versionNumber() : null;
        String draftAuthor = draftDto != null ? draftDto.createdByName() : null;
        return new ChecklistDetailResponse(
                entity.getId(),
                entity.getCountry().getId(),
                entity.getCountry().getName(),
                entity.getCountry().isFallback(),
                entity.getRole().getId(),
                entity.getRole().getName(),
                entity.getRole().getCategory(),
                entity.getRegion() != null ? entity.getRegion().getId() : null,
                entity.getRegion() != null ? entity.getRegion().getName() : "All",
                entity.getCondition() != null ? entity.getCondition().getId() : null,
                entity.getCondition() != null ? entity.getCondition().getName() : "All conditions",
                entity.getStatus(),
                resolveStatusLabel(entity.getStatus(), publishedVer),
                entity.getOpenCasesOnOlderVersions(),
                resolveOpenCasesDisplay(entity, entity.getActiveDraftVersion(), draftAuthor),
                publishedDto,
                draftDto,
                effectiveDocs,
                approvals,
                versionCount,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private String resolveStatusLabel(ChecklistStatus status, Integer publishedVer) {
        return switch (status) {
            case PUBLISHED -> "Published" + (publishedVer != null ? " v" + publishedVer : "");
            case WAITING_FOR_APPROVAL -> "Waiting for approval";
            case DRAFT -> "Draft";
            case USES_FALLBACK -> "Uses fallback";
        };
    }

    private String resolveOpenCasesDisplay(Checklist entity, ChecklistVersion draft, String draftAuthor) {
        if (entity.getStatus() == ChecklistStatus.WAITING_FOR_APPROVAL && draft != null) {
            return "Draft v" + draft.getVersionNumber() + " by " + (draftAuthor != null ? draftAuthor : "Admin");
        }
        if (entity.getStatus() == ChecklistStatus.DRAFT || entity.getStatus() == ChecklistStatus.USES_FALLBACK) {
            return "Uses fallback";
        }
        return entity.getOpenCasesOnOlderVersions() + " open cases on older versions";
    }
}
