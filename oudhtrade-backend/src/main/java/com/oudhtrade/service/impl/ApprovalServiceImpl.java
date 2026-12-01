package com.oudhtrade.service.impl;

import com.oudhtrade.dto.request.ApprovalRequest;
import com.oudhtrade.dto.response.ChecklistDetailResponse;
import com.oudhtrade.entity.Approval;
import com.oudhtrade.entity.Checklist;
import com.oudhtrade.entity.ChecklistDocument;
import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.entity.User;
import com.oudhtrade.enums.ApprovalStatus;
import com.oudhtrade.enums.ChecklistStatus;
import com.oudhtrade.enums.UserRole;
import com.oudhtrade.enums.VersionStatus;
import com.oudhtrade.exception.BadRequestException;
import com.oudhtrade.exception.UnauthorizedException;
import com.oudhtrade.repository.ApprovalRepository;
import com.oudhtrade.repository.ChecklistDocumentRepository;
import com.oudhtrade.repository.ChecklistRepository;
import com.oudhtrade.repository.ChecklistVersionRepository;
import com.oudhtrade.service.ApprovalService;
import com.oudhtrade.service.AuditService;
import com.oudhtrade.service.UserService;
import com.oudhtrade.util.ValidationUtil;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalServiceImpl implements ApprovalService {

    private final ChecklistRepository checklistRepository;
    private final ChecklistVersionRepository versionRepository;
    private final ChecklistDocumentRepository checklistDocumentRepository;
    private final ApprovalRepository approvalRepository;
    private final ChecklistSupport checklistSupport;
    private final AuditService auditService;
    private final UserService userService;

    public ApprovalServiceImpl(
            ChecklistRepository checklistRepository,
            ChecklistVersionRepository versionRepository,
            ChecklistDocumentRepository checklistDocumentRepository,
            ApprovalRepository approvalRepository,
            ChecklistSupport checklistSupport,
            AuditService auditService,
            UserService userService) {
        this.checklistRepository = checklistRepository;
        this.versionRepository = versionRepository;
        this.checklistDocumentRepository = checklistDocumentRepository;
        this.approvalRepository = approvalRepository;
        this.checklistSupport = checklistSupport;
        this.auditService = auditService;
        this.userService = userService;
    }

    @Override
    @Transactional
    public ChecklistDetailResponse submitForApproval(UUID checklistId, ApprovalRequest request) {
        User actor = requireEditor();
        Checklist checklist = checklistSupport.loadActiveChecklist(checklistId);
        ChecklistVersion draft = checklist.getActiveDraftVersion();

        if (draft == null || draft.getStatus() != VersionStatus.DRAFT) {
            throw new BadRequestException("Only an active DRAFT version can be submitted for approval.");
        }

        List<ChecklistDocument> docs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(draft.getId());
        if (docs.isEmpty()) {
            throw new BadRequestException("Add at least one document to the draft before submitting for approval.");
        }

        if (request != null && ValidationUtil.hasText(request.changeSummary())) {
            draft.setChangeSummary(request.changeSummary().trim());
        }
        draft.setStatus(VersionStatus.WAITING_FOR_APPROVAL);
        draft.setSubmittedBy(actor);
        draft.setSubmittedAt(Instant.now());
        draft.setAffectedCasesCount(checklist.getOpenCasesOnOlderVersions());
        versionRepository.save(draft);

        if (checklist.getCurrentPublishedVersion() == null) {
            checklist.setStatus(ChecklistStatus.WAITING_FOR_APPROVAL);
        }
        checklistRepository.save(checklist);

        Approval approval = new Approval();
        approval.setChecklist(checklist);
        approval.setChecklistVersion(draft);
        approval.setRequestedBy(actor);
        approval.setRequestedAt(Instant.now());
        approval.setDecision(ApprovalStatus.PENDING);
        approval.setComments(request != null && ValidationUtil.hasText(request.comments())
                ? request.comments().trim()
                : draft.getChangeSummary());
        approvalRepository.save(approval);

        Integer prevVer = checklist.getCurrentPublishedVersion() != null
                ? checklist.getCurrentPublishedVersion().getVersionNumber()
                : (draft.getPreviousVersion() != null ? draft.getPreviousVersion().getVersionNumber() : null);

        auditService.record(
                "CHECKLIST_VERSION",
                draft.getId(),
                checklist.getId(),
                actor,
                "SUBMITTED_FOR_APPROVAL",
                prevVer,
                draft.getVersionNumber(),
                "Submitted " + checklist.getCountry().getName() + " / " + checklist.getRole().getName()
                        + " Draft v" + draft.getVersionNumber() + " for compliance approval.");

        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(checklist.getId()));
    }

    @Override
    @Transactional
    public ChecklistDetailResponse approveChecklist(UUID checklistId, ApprovalRequest request) {
        User reviewer = requireApprover();
        Checklist checklist = checklistSupport.loadActiveChecklist(checklistId);
        ChecklistVersion draft = checklist.getActiveDraftVersion();

        if (draft == null || draft.getStatus() != VersionStatus.WAITING_FOR_APPROVAL) {
            throw new BadRequestException("This checklist does not have a version waiting for approval.");
        }

        Approval pending = approvalRepository
                .findFirstByChecklistVersionIdAndDecisionOrderByRequestedAtDesc(draft.getId(), ApprovalStatus.PENDING)
                .orElseGet(() -> {
                    Approval created = new Approval();
                    created.setChecklist(checklist);
                    created.setChecklistVersion(draft);
                    created.setRequestedBy(draft.getSubmittedBy() != null ? draft.getSubmittedBy() : draft.getCreatedBy());
                    return created;
                });

        pending.setDecision(ApprovalStatus.APPROVED);
        pending.setReviewer(reviewer);
        pending.setReviewedAt(Instant.now());
        pending.setComments(request != null && ValidationUtil.hasText(request.comments())
                ? request.comments().trim()
                : "Approved by " + reviewer.getFullName() + ".");
        approvalRepository.save(pending);

        Integer prevVer = checklist.getCurrentPublishedVersion() != null
                ? checklist.getCurrentPublishedVersion().getVersionNumber()
                : null;

        auditService.record(
                "APPROVAL",
                pending.getId(),
                checklist.getId(),
                reviewer,
                "APPROVED",
                prevVer,
                draft.getVersionNumber(),
                "Approved " + checklist.getCountry().getName() + " / " + checklist.getRole().getName()
                        + " v" + draft.getVersionNumber() + ".");

        boolean autoPublish = request == null || request.autoPublish() == null || request.autoPublish();
        if (autoPublish) {
            publishVersionInternal(checklist, draft, reviewer);
        } else {
            draft.setStatus(VersionStatus.APPROVED);
            versionRepository.save(draft);
        }

        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(checklist.getId()));
    }

    @Override
    @Transactional
    public ChecklistDetailResponse rejectChecklist(UUID checklistId, ApprovalRequest request) {
        User reviewer = requireApprover();
        if (request == null || !ValidationUtil.hasText(request.comments())) {
            throw new BadRequestException("Please provide a rejection reason so the author can revise the draft.");
        }

        Checklist checklist = checklistSupport.loadActiveChecklist(checklistId);
        ChecklistVersion waiting = checklist.getActiveDraftVersion();
        if (waiting == null || waiting.getStatus() != VersionStatus.WAITING_FOR_APPROVAL) {
            throw new BadRequestException("This checklist does not have a version waiting for approval.");
        }

        Approval pending = approvalRepository
                .findFirstByChecklistVersionIdAndDecisionOrderByRequestedAtDesc(waiting.getId(), ApprovalStatus.PENDING)
                .orElseGet(() -> {
                    Approval created = new Approval();
                    created.setChecklist(checklist);
                    created.setChecklistVersion(waiting);
                    created.setRequestedBy(waiting.getSubmittedBy() != null ? waiting.getSubmittedBy() : waiting.getCreatedBy());
                    return created;
                });

        pending.setDecision(ApprovalStatus.REJECTED);
        pending.setReviewer(reviewer);
        pending.setReviewedAt(Instant.now());
        pending.setComments(request.comments().trim());
        approvalRepository.save(pending);

        // Preserve rejected version immutably in History and create next editable DRAFT
        waiting.setStatus(VersionStatus.REJECTED);
        versionRepository.save(waiting);

        int nextVersionNumber = versionRepository.findMaxVersionNumber(checklist.getId()) + 1;
        ChecklistVersion nextDraft = new ChecklistVersion();
        nextDraft.setChecklist(checklist);
        nextDraft.setVersionNumber(nextVersionNumber);
        nextDraft.setStatus(VersionStatus.DRAFT);
        nextDraft.setPreviousVersion(waiting);
        nextDraft.setChangeSummary("Revision after rejection of v" + waiting.getVersionNumber() + ": " + request.comments().trim());
        nextDraft.setCreatedBy(waiting.getCreatedBy());
        nextDraft = versionRepository.save(nextDraft);

        List<ChecklistDocument> cloned = checklistSupport.cloneDocuments(
                nextDraft,
                waiting.getId(),
                checklist.getCountry(),
                checklist.getRole());
        nextDraft.getDocuments().addAll(cloned);
        versionRepository.save(nextDraft);

        checklist.setActiveDraftVersion(nextDraft);
        if (checklist.getCurrentPublishedVersion() == null) {
            checklist.setStatus(ChecklistStatus.DRAFT);
        }
        checklistRepository.save(checklist);

        auditService.record(
                "CHECKLIST_VERSION",
                waiting.getId(),
                checklist.getId(),
                reviewer,
                "REJECTED",
                waiting.getVersionNumber(),
                nextDraft.getVersionNumber(),
                "Rejected " + checklist.getCountry().getName() + " / " + checklist.getRole().getName()
                        + " v" + waiting.getVersionNumber() + ": " + request.comments().trim());

        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(checklist.getId()));
    }

    @Override
    @Transactional
    public ChecklistDetailResponse publishChecklist(UUID checklistId) {
        User publisher = requireApprover();
        Checklist checklist = checklistSupport.loadActiveChecklist(checklistId);
        ChecklistVersion target = checklist.getActiveDraftVersion();

        if (target == null) {
            throw new BadRequestException("No active draft or approved version found to publish.");
        }
        if (target.getStatus() == VersionStatus.DRAFT) {
            throw new BadRequestException("Draft v" + target.getVersionNumber() + " must be submitted for approval before publishing.");
        }
        if (target.getStatus() == VersionStatus.WAITING_FOR_APPROVAL) {
            approvalRepository
                    .findFirstByChecklistVersionIdAndDecisionOrderByRequestedAtDesc(target.getId(), ApprovalStatus.PENDING)
                    .ifPresent(pending -> {
                        pending.setDecision(ApprovalStatus.APPROVED);
                        pending.setReviewer(publisher);
                        pending.setReviewedAt(Instant.now());
                        pending.setComments("Approved and published by " + publisher.getFullName() + ".");
                        approvalRepository.save(pending);
                    });
        }

        publishVersionInternal(checklist, target, publisher);
        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(checklist.getId()));
    }

    private void publishVersionInternal(Checklist checklist, ChecklistVersion target, User publisher) {
        ChecklistVersion previousPublished = checklist.getCurrentPublishedVersion();
        Integer previousVersionNum = previousPublished != null ? previousPublished.getVersionNumber() : null;

        if (previousPublished != null && !previousPublished.getId().equals(target.getId())) {
            previousPublished.setStatus(VersionStatus.ARCHIVED);
            versionRepository.save(previousPublished);
        }

        target.setStatus(VersionStatus.PUBLISHED);
        target.setPublishedBy(publisher);
        target.setPublishedAt(Instant.now());
        versionRepository.save(target);

        checklist.setCurrentPublishedVersion(target);
        checklist.setActiveDraftVersion(null);
        checklist.setStatus(ChecklistStatus.PUBLISHED);
        checklistRepository.save(checklist);

        auditService.record(
                "CHECKLIST_VERSION",
                target.getId(),
                checklist.getId(),
                publisher,
                "PUBLISHED",
                previousVersionNum,
                target.getVersionNumber(),
                "Published " + checklist.getCountry().getName() + " / " + checklist.getRole().getName()
                        + " v" + target.getVersionNumber()
                        + (previousVersionNum != null ? " (archived v" + previousVersionNum + ")." : "."));
    }

    private User requireEditor() {
        User actor = userService.getCurrentAuthenticatedUser();
        if (actor.getRole() == UserRole.VIEWER) {
            throw new UnauthorizedException("Viewer accounts cannot submit checklists for approval.");
        }
        return actor;
    }

    private User requireApprover() {
        User actor = userService.getCurrentAuthenticatedUser();
        if (actor.getRole() != UserRole.APPROVER && actor.getRole() != UserRole.SUPER_ADMIN) {
            throw new UnauthorizedException(
                    "Approval permission required. Sign in as Compliance Approver or Super Admin to approve, reject, or publish.");
        }
        return actor;
    }
}
