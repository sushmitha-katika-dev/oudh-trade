package com.oudhtrade.service.impl;

import com.oudhtrade.dto.request.ChecklistRequest;
import com.oudhtrade.dto.response.ChecklistDetailResponse;
import com.oudhtrade.dto.response.ChecklistResponse;
import com.oudhtrade.dto.response.ImpactPreviewResponse;
import com.oudhtrade.dto.response.PagedResponse;
import com.oudhtrade.entity.BusinessConditionEntity;
import com.oudhtrade.entity.Checklist;
import com.oudhtrade.entity.ChecklistDocument;
import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.entity.Country;
import com.oudhtrade.entity.Region;
import com.oudhtrade.entity.Role;
import com.oudhtrade.entity.User;
import com.oudhtrade.enums.ChecklistStatus;
import com.oudhtrade.enums.UserRole;
import com.oudhtrade.enums.VersionStatus;
import com.oudhtrade.exception.BadRequestException;
import com.oudhtrade.exception.DuplicateResourceException;
import com.oudhtrade.exception.ResourceNotFoundException;
import com.oudhtrade.exception.UnauthorizedException;
import com.oudhtrade.mapper.ChecklistMapper;
import com.oudhtrade.repository.BusinessConditionRepository;
import com.oudhtrade.repository.ChecklistDocumentRepository;
import com.oudhtrade.repository.ChecklistRepository;
import com.oudhtrade.repository.ChecklistVersionRepository;
import com.oudhtrade.repository.CountryRepository;
import com.oudhtrade.repository.RegionRepository;
import com.oudhtrade.repository.RoleRepository;
import com.oudhtrade.service.AuditService;
import com.oudhtrade.service.ChecklistService;
import com.oudhtrade.service.UserService;
import com.oudhtrade.util.ValidationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChecklistServiceImpl implements ChecklistService {

    private final ChecklistRepository checklistRepository;
    private final ChecklistVersionRepository versionRepository;
    private final ChecklistDocumentRepository checklistDocumentRepository;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final RoleRepository roleRepository;
    private final BusinessConditionRepository conditionRepository;
    private final ChecklistMapper checklistMapper;
    private final ChecklistSupport checklistSupport;
    private final AuditService auditService;
    private final UserService userService;

    public ChecklistServiceImpl(
            ChecklistRepository checklistRepository,
            ChecklistVersionRepository versionRepository,
            ChecklistDocumentRepository checklistDocumentRepository,
            CountryRepository countryRepository,
            RegionRepository regionRepository,
            RoleRepository roleRepository,
            BusinessConditionRepository conditionRepository,
            ChecklistMapper checklistMapper,
            ChecklistSupport checklistSupport,
            AuditService auditService,
            UserService userService) {
        this.checklistRepository = checklistRepository;
        this.versionRepository = versionRepository;
        this.checklistDocumentRepository = checklistDocumentRepository;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.roleRepository = roleRepository;
        this.conditionRepository = conditionRepository;
        this.checklistMapper = checklistMapper;
        this.checklistSupport = checklistSupport;
        this.auditService = auditService;
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ChecklistResponse> listChecklists(
            String country,
            String role,
            String condition,
            String region,
            String status,
            String search,
            int page,
            int size) {
        Sort sort = Sort.by(
                Sort.Order.asc("country.displayOrder"),
                Sort.Order.asc("country.name"),
                Sort.Order.asc("role.displayOrder"),
                Sort.Order.asc("role.name"));
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sort);

        Page<ChecklistResponse> mapped = checklistRepository
                .findAll(ChecklistSpecification.filterBy(country, role, condition, region, status, search), pageable)
                .map(entity -> {
                    ChecklistVersion docVersion = entity.getActiveDraftVersion() != null
                            ? entity.getActiveDraftVersion()
                            : entity.getCurrentPublishedVersion();
                    List<ChecklistDocument> docs = docVersion != null
                            ? checklistDocumentRepository.findByChecklistVersionIdWithDetails(docVersion.getId())
                            : List.of();
                    return checklistMapper.toSummaryResponse(entity, docs);
                });
        return PagedResponse.from(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public ChecklistDetailResponse getChecklistDetail(UUID id) {
        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(id));
    }

    @Override
    @Transactional
    public ChecklistDetailResponse createChecklist(ChecklistRequest request) {
        User actor = requireEditor();

        Country country = countryRepository.findById(request.countryId())
                .orElseThrow(() -> new ResourceNotFoundException("Country not found: " + request.countryId()));
        Role role = roleRepository.findById(request.roleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.roleId()));
        Region region = resolveRegion(request.regionId(), country);
        BusinessConditionEntity condition = resolveCondition(request.conditionId());

        assertNoDuplicateScope(country, role, region, condition, null);

        Checklist checklist = new Checklist();
        checklist.setCountry(country);
        checklist.setRole(role);
        checklist.setRegion(region);
        checklist.setCondition(condition);
        checklist.setStatus(ChecklistStatus.DRAFT);
        checklist.setCreatedBy(actor);
        checklist = checklistRepository.save(checklist);

        ChecklistVersion draft = new ChecklistVersion();
        draft.setChecklist(checklist);
        draft.setVersionNumber(1);
        draft.setStatus(VersionStatus.DRAFT);
        draft.setChangeSummary(ValidationUtil.hasText(request.changeSummary())
                ? request.changeSummary().trim()
                : "Created initial Draft v1 for " + country.getName() + " / " + role.getName() + ".");
        draft.setCreatedBy(actor);
        draft = versionRepository.save(draft);

        List<ChecklistDocument> docs = checklistSupport.buildDocuments(draft, request.documents(), country, role);
        draft.getDocuments().addAll(docs);
        versionRepository.save(draft);

        checklist.setActiveDraftVersion(draft);
        checklist = checklistRepository.save(checklist);

        auditService.record(
                "CHECKLIST_VERSION",
                draft.getId(),
                checklist.getId(),
                actor,
                "CREATED_DRAFT",
                null,
                1,
                "Created Draft v1 for " + country.getName() + " / " + role.getName()
                        + " (" + docs.size() + " document" + (docs.size() == 1 ? "" : "s") + ").");

        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(checklist.getId()));
    }

    @Override
    @Transactional
    public ChecklistDetailResponse updateChecklist(UUID id, ChecklistRequest request) {
        User actor = requireEditor();
        Checklist checklist = checklistSupport.loadActiveChecklist(id);

        Country country = countryRepository.findById(request.countryId())
                .orElseThrow(() -> new ResourceNotFoundException("Country not found: " + request.countryId()));
        Role role = roleRepository.findById(request.roleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.roleId()));
        Region region = resolveRegion(request.regionId(), country);
        BusinessConditionEntity condition = resolveCondition(request.conditionId());

        assertNoDuplicateScope(country, role, region, condition, checklist.getId());

        ChecklistVersion activeDraft = checklist.getActiveDraftVersion();
        if (activeDraft != null && activeDraft.getStatus() == VersionStatus.WAITING_FOR_APPROVAL) {
            throw new DuplicateResourceException(
                    "Draft v" + activeDraft.getVersionNumber()
                            + " is waiting for approval. An approver must review it before further edits.");
        }

        checklist.setCountry(country);
        checklist.setRole(role);
        checklist.setRegion(region);
        checklist.setCondition(condition);

        Integer prevPublished = checklist.getCurrentPublishedVersion() != null
                ? checklist.getCurrentPublishedVersion().getVersionNumber()
                : null;
        String actionName;

        if (activeDraft != null && activeDraft.getStatus() == VersionStatus.DRAFT) {
            activeDraft.setChangeSummary(ValidationUtil.hasText(request.changeSummary())
                    ? request.changeSummary().trim()
                    : "Updated Draft v" + activeDraft.getVersionNumber() + ".");
            List<ChecklistDocument> oldDocs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(activeDraft.getId());
            checklistDocumentRepository.deleteAll(oldDocs);
            checklistDocumentRepository.flush();

            List<ChecklistDocument> updatedDocs = checklistSupport.buildDocuments(activeDraft, request.documents(), country, role);
            activeDraft.getDocuments().clear();
            activeDraft.getDocuments().addAll(updatedDocs);
            versionRepository.save(activeDraft);
            actionName = "UPDATED_DRAFT";
        } else {
            int nextVersion = versionRepository.findMaxVersionNumber(checklist.getId()) + 1;
            ChecklistVersion newDraft = new ChecklistVersion();
            newDraft.setChecklist(checklist);
            newDraft.setVersionNumber(nextVersion);
            newDraft.setStatus(VersionStatus.DRAFT);
            newDraft.setPreviousVersion(checklist.getCurrentPublishedVersion());
            newDraft.setAffectedCasesCount(checklist.getOpenCasesOnOlderVersions());
            newDraft.setChangeSummary(ValidationUtil.hasText(request.changeSummary())
                    ? request.changeSummary().trim()
                    : "Created Draft v" + nextVersion + " for " + country.getName() + " / " + role.getName() + ".");
            newDraft.setCreatedBy(actor);
            newDraft = versionRepository.save(newDraft);

            List<ChecklistDocument> newDocs;
            if (request.documents() != null) {
                newDocs = checklistSupport.buildDocuments(newDraft, request.documents(), country, role);
            } else if (checklist.getCurrentPublishedVersion() != null) {
                newDocs = checklistSupport.cloneDocuments(newDraft, checklist.getCurrentPublishedVersion().getId(), country, role);
            } else {
                newDocs = List.of();
            }
            newDraft.getDocuments().addAll(newDocs);
            versionRepository.save(newDraft);

            checklist.setActiveDraftVersion(newDraft);
            if (checklist.getStatus() == ChecklistStatus.USES_FALLBACK) {
                checklist.setStatus(ChecklistStatus.DRAFT);
            }
            activeDraft = newDraft;
            actionName = "CREATED_DRAFT_VERSION";
        }

        checklistRepository.save(checklist);

        auditService.record(
                "CHECKLIST_VERSION",
                activeDraft.getId(),
                checklist.getId(),
                actor,
                actionName,
                prevPublished,
                activeDraft.getVersionNumber(),
                "Saved Draft v" + activeDraft.getVersionNumber() + " for " + country.getName() + " / " + role.getName() + ".");

        return checklistSupport.buildDetail(checklistSupport.loadActiveChecklist(checklist.getId()));
    }

    @Override
    @Transactional
    public void deleteChecklist(UUID id) {
        User actor = requireEditor();
        Checklist checklist = checklistSupport.loadActiveChecklist(id);

        if (checklist.getCurrentPublishedVersion() != null
                || checklist.getStatus() == ChecklistStatus.PUBLISHED
                || checklist.getOpenCasesOnOlderVersions() > 0) {
            throw new DuplicateResourceException(
                    "Cannot delete published checklist '" + checklist.getCountry().getName() + " / "
                            + checklist.getRole().getName() + "' because it is currently active"
                            + (checklist.getOpenCasesOnOlderVersions() > 0
                                    ? " with " + checklist.getOpenCasesOnOlderVersions() + " open cases"
                                    : "")
                            + ". Edit it to create a new draft version instead.");
        }

        if (checklist.getStatus() == ChecklistStatus.WAITING_FOR_APPROVAL
                || (checklist.getActiveDraftVersion() != null
                        && checklist.getActiveDraftVersion().getStatus() == VersionStatus.WAITING_FOR_APPROVAL)) {
            throw new DuplicateResourceException(
                    "Cannot delete checklist '" + checklist.getCountry().getName() + " / "
                            + checklist.getRole().getName() + "' while waiting for approval.");
        }

        checklist.setDeleted(true);
        checklistRepository.save(checklist);

        auditService.record(
                "CHECKLIST",
                checklist.getId(),
                checklist.getId(),
                actor,
                "DELETED_CHECKLIST",
                checklist.getActiveDraftVersion() != null ? checklist.getActiveDraftVersion().getVersionNumber() : null,
                null,
                "Deleted unpublished checklist '" + checklist.getCountry().getName() + " / "
                        + checklist.getRole().getName() + "' (historical records preserved).");
    }

    @Override
    @Transactional(readOnly = true)
    public ImpactPreviewResponse previewImpact(UUID id) {
        Checklist checklist = checklistSupport.loadActiveChecklist(id);
        ChecklistVersion draft = checklist.getActiveDraftVersion();
        if (draft == null) {
            throw new BadRequestException("This checklist does not have an active draft to preview.");
        }

        ChecklistVersion baseline = checklist.getCurrentPublishedVersion();
        List<ChecklistDocument> leftDocs = baseline != null
                ? checklistDocumentRepository.findByChecklistVersionIdWithDetails(baseline.getId())
                : List.of();
        List<ChecklistDocument> rightDocs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(draft.getId());

        List<ImpactPreviewResponse.DocumentDiffItem> diffs = checklistSupport.computeDocumentDiffs(leftDocs, rightDocs);
        List<String> warnings = new ArrayList<>();

        if (rightDocs.isEmpty()) {
            warnings.add("Draft contains 0 documents. Add at least one document before submitting for approval.");
        }
        long removedRequired = diffs.stream()
                .filter(d -> "REMOVED".equals(d.changeType()) && Boolean.TRUE.equals(d.previousRequired()))
                .count();
        if (removedRequired > 0) {
            warnings.add(removedRequired + " previously required document(s) will be removed for new applicants.");
        }
        if (checklist.getOpenCasesOnOlderVersions() > 0) {
            warnings.add(checklist.getOpenCasesOnOlderVersions()
                    + " open case(s) on older versions will stay pinned to their starting version.");
        }

        long fallbackCount = 0;
        if (checklist.getCountry().isFallback()) {
            fallbackCount = checklistRepository.findAll(ChecklistSpecification.filterBy(null, null, null, null, "USES_FALLBACK", null)).size()
                    + checklistRepository.findAll(ChecklistSpecification.filterBy(null, null, null, null, "DRAFT", null)).size();
            warnings.add("Changes to the global Fallback checklist apply to all countries without a published checklist.");
        }

        return new ImpactPreviewResponse(
                checklist.getId(),
                checklist.getCountry().getName(),
                checklist.getRole().getName(),
                checklist.getRegion() != null ? checklist.getRegion().getName() : "All",
                checklist.getCondition() != null ? checklist.getCondition().getName() : "All conditions",
                draft.getVersionNumber(),
                baseline != null ? baseline.getVersionNumber() : null,
                checklist.getOpenCasesOnOlderVersions(),
                fallbackCount,
                draft.getChangeSummary(),
                warnings,
                diffs);
    }

    private void assertNoDuplicateScope(
            Country country,
            Role role,
            Region region,
            BusinessConditionEntity condition,
            UUID excludeId) {
        if (checklistRepository.existsDuplicateScope(
                country.getId(),
                role.getId(),
                region != null ? region.getId() : null,
                condition != null ? condition.getId() : null,
                excludeId)) {
            throw new DuplicateResourceException(
                    "An active checklist already exists for " + country.getName() + " / " + role.getName()
                            + (region != null ? " (" + region.getName() + ")" : "")
                            + (condition != null ? " [" + condition.getName() + "]" : "") + ".");
        }
    }

    private Region resolveRegion(UUID regionId, Country country) {
        if (regionId == null) {
            return null;
        }
        Region region = regionRepository.findById(regionId)
                .orElseThrow(() -> new ResourceNotFoundException("Region not found: " + regionId));
        if (!region.getCountry().getId().equals(country.getId())) {
            throw new BadRequestException("Region '" + region.getName() + "' does not belong to " + country.getName() + ".");
        }
        return region;
    }

    private BusinessConditionEntity resolveCondition(UUID conditionId) {
        if (conditionId == null) {
            return null;
        }
        return conditionRepository.findById(conditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Business condition not found: " + conditionId));
    }

    private User requireEditor() {
        User actor = userService.getCurrentAuthenticatedUser();
        if (actor.getRole() == UserRole.VIEWER) {
            throw new UnauthorizedException("Viewer accounts cannot create, modify, or delete checklists.");
        }
        return actor;
    }
}
