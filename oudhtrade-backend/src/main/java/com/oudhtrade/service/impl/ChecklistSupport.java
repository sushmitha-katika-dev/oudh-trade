package com.oudhtrade.service.impl;

import com.oudhtrade.dto.request.DocumentRequest;
import com.oudhtrade.dto.response.ApprovalResponse;
import com.oudhtrade.dto.response.ChecklistDetailResponse;
import com.oudhtrade.dto.response.ChecklistVersionResponse;
import com.oudhtrade.dto.response.DocumentResponse;
import com.oudhtrade.dto.response.ImpactPreviewResponse;
import com.oudhtrade.entity.Approval;
import com.oudhtrade.entity.Checklist;
import com.oudhtrade.entity.ChecklistDocument;
import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.entity.Country;
import com.oudhtrade.entity.DocumentType;
import com.oudhtrade.entity.Role;
import com.oudhtrade.exception.ResourceNotFoundException;
import com.oudhtrade.mapper.ChecklistMapper;
import com.oudhtrade.mapper.DocumentMapper;
import com.oudhtrade.repository.ApprovalRepository;
import com.oudhtrade.repository.ChecklistDocumentRepository;
import com.oudhtrade.repository.ChecklistRepository;
import com.oudhtrade.repository.ChecklistVersionRepository;
import com.oudhtrade.repository.CountryRepository;
import com.oudhtrade.repository.DocumentTypeRepository;
import com.oudhtrade.repository.RoleRepository;
import com.oudhtrade.util.ValidationUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ChecklistSupport {

    private final ChecklistRepository checklistRepository;
    private final ChecklistVersionRepository versionRepository;
    private final ChecklistDocumentRepository checklistDocumentRepository;
    private final ApprovalRepository approvalRepository;
    private final CountryRepository countryRepository;
    private final RoleRepository roleRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final ChecklistMapper checklistMapper;
    private final DocumentMapper documentMapper;

    ChecklistSupport(
            ChecklistRepository checklistRepository,
            ChecklistVersionRepository versionRepository,
            ChecklistDocumentRepository checklistDocumentRepository,
            ApprovalRepository approvalRepository,
            CountryRepository countryRepository,
            RoleRepository roleRepository,
            DocumentTypeRepository documentTypeRepository,
            ChecklistMapper checklistMapper,
            DocumentMapper documentMapper) {
        this.checklistRepository = checklistRepository;
        this.versionRepository = versionRepository;
        this.checklistDocumentRepository = checklistDocumentRepository;
        this.approvalRepository = approvalRepository;
        this.countryRepository = countryRepository;
        this.roleRepository = roleRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.checklistMapper = checklistMapper;
        this.documentMapper = documentMapper;
    }

    Checklist loadActiveChecklist(UUID id) {
        return checklistRepository.findActiveByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist not found: " + id));
    }

    ChecklistDetailResponse buildDetail(Checklist entity) {
        ChecklistVersionResponse publishedDto = entity.getCurrentPublishedVersion() != null
                ? buildVersionResponse(entity.getCurrentPublishedVersion())
                : null;
        ChecklistVersionResponse draftDto = entity.getActiveDraftVersion() != null
                ? buildVersionResponse(entity.getActiveDraftVersion())
                : null;

        List<DocumentResponse> effectiveDocs;
        if (draftDto != null) {
            effectiveDocs = draftDto.documents();
        } else if (publishedDto != null) {
            effectiveDocs = publishedDto.documents();
        } else {
            effectiveDocs = resolveFallbackDocuments();
        }

        List<ApprovalResponse> approvals = approvalRepository.findByChecklistIdOrderByRequestedAtDesc(entity.getId())
                .stream()
                .map(checklistMapper::toApprovalResponse)
                .toList();

        int versionCount = versionRepository.findByChecklistIdOrderByVersionNumberDesc(entity.getId()).size();
        return checklistMapper.toDetailResponse(entity, publishedDto, draftDto, effectiveDocs, approvals, versionCount);
    }

    ChecklistVersionResponse buildVersionResponse(ChecklistVersion version) {
        Approval latestApproval = approvalRepository
                .findFirstByChecklistVersionIdOrderByRequestedAtDesc(version.getId())
                .orElse(null);
        List<ChecklistDocument> docs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(version.getId());
        return checklistMapper.toVersionResponse(version, latestApproval, docs);
    }

    List<ChecklistDocument> buildDocuments(
            ChecklistVersion version,
            List<DocumentRequest> requests,
            Country defaultCountry,
            Role defaultRole) {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }
        List<ChecklistDocument> result = new ArrayList<>();
        int index = 1;
        for (DocumentRequest req : requests) {
            DocumentType docType = documentTypeRepository.findById(req.documentTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + req.documentTypeId()));

            Country applicableCountry = req.applicableCountryId() != null
                    ? countryRepository.findById(req.applicableCountryId())
                            .orElseThrow(() -> new ResourceNotFoundException("Country not found: " + req.applicableCountryId()))
                    : defaultCountry;

            Role applicableRole = req.applicableRoleId() != null
                    ? roleRepository.findById(req.applicableRoleId())
                            .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + req.applicableRoleId()))
                    : defaultRole;

            ChecklistDocument doc = new ChecklistDocument();
            doc.setChecklistVersion(version);
            doc.setDocumentType(docType);
            doc.setDocumentName(req.documentName().trim());
            doc.setDocumentTypeLabel(ValidationUtil.hasText(req.documentTypeLabel())
                    ? req.documentTypeLabel().trim()
                    : docType.getCategory());
            doc.setDescription(ValidationUtil.hasText(req.description())
                    ? req.description().trim()
                    : docType.getDescription());
            doc.setRequired(req.required());
            doc.setAcceptedFormats(ValidationUtil.normalizeFormats(req.acceptedFormats()));
            doc.setMaxFileSizeMb(req.maxFileSizeMb());
            doc.setExpiryRequired(req.expiryRequired());
            doc.setApplicableCountry(applicableCountry);
            doc.setApplicableRole(applicableRole);
            doc.setDisplayOrder(req.displayOrder() > 0 ? req.displayOrder() : index);
            result.add(doc);
            index++;
        }
        result.sort(Comparator.comparingInt(ChecklistDocument::getDisplayOrder));
        return result;
    }

    List<ChecklistDocument> cloneDocuments(
            ChecklistVersion targetVersion,
            UUID sourceVersionId,
            Country defaultCountry,
            Role defaultRole) {
        List<ChecklistDocument> sourceDocs = checklistDocumentRepository.findByChecklistVersionIdWithDetails(sourceVersionId);
        List<ChecklistDocument> cloned = new ArrayList<>();
        for (ChecklistDocument src : sourceDocs) {
            ChecklistDocument copy = new ChecklistDocument();
            copy.setChecklistVersion(targetVersion);
            copy.setDocumentType(src.getDocumentType());
            copy.setDocumentName(src.getDocumentName());
            copy.setDocumentTypeLabel(src.getDocumentTypeLabel());
            copy.setDescription(src.getDescription());
            copy.setRequired(src.isRequired());
            copy.setAcceptedFormats(src.getAcceptedFormats());
            copy.setMaxFileSizeMb(src.getMaxFileSizeMb());
            copy.setExpiryRequired(src.isExpiryRequired());
            copy.setApplicableCountry(src.getApplicableCountry() != null ? src.getApplicableCountry() : defaultCountry);
            copy.setApplicableRole(src.getApplicableRole() != null ? src.getApplicableRole() : defaultRole);
            copy.setDisplayOrder(src.getDisplayOrder());
            cloned.add(copy);
        }
        return cloned;
    }

    List<ImpactPreviewResponse.DocumentDiffItem> computeDocumentDiffs(
            List<ChecklistDocument> leftDocs,
            List<ChecklistDocument> rightDocs) {
        Map<UUID, ChecklistDocument> leftMap = new LinkedHashMap<>();
        for (ChecklistDocument d : leftDocs) {
            leftMap.put(d.getDocumentType().getId(), d);
        }
        Map<UUID, ChecklistDocument> rightMap = new LinkedHashMap<>();
        for (ChecklistDocument d : rightDocs) {
            rightMap.put(d.getDocumentType().getId(), d);
        }

        List<ImpactPreviewResponse.DocumentDiffItem> diffs = new ArrayList<>();
        for (Map.Entry<UUID, ChecklistDocument> entry : rightMap.entrySet()) {
            ChecklistDocument rightDoc = entry.getValue();
            ChecklistDocument leftDoc = leftMap.get(entry.getKey());
            if (leftDoc == null) {
                diffs.add(new ImpactPreviewResponse.DocumentDiffItem(
                        "ADDED",
                        rightDoc.getDocumentName(),
                        null,
                        rightDoc.isRequired(),
                        (rightDoc.isRequired() ? "Required" : "Optional") + " • "
                                + rightDoc.getAcceptedFormats() + " (max " + rightDoc.getMaxFileSizeMb() + " MB)"
                                + (rightDoc.isExpiryRequired() ? " • Expiry required" : "")));
            } else {
                List<String> changes = describeChanges(leftDoc, rightDoc);
                diffs.add(new ImpactPreviewResponse.DocumentDiffItem(
                        changes.isEmpty() ? "UNCHANGED" : "MODIFIED",
                        rightDoc.getDocumentName(),
                        leftDoc.isRequired(),
                        rightDoc.isRequired(),
                        changes.isEmpty() ? "No rule changes" : String.join("; ", changes)));
            }
        }

        for (Map.Entry<UUID, ChecklistDocument> entry : leftMap.entrySet()) {
            if (!rightMap.containsKey(entry.getKey())) {
                ChecklistDocument leftDoc = entry.getValue();
                diffs.add(new ImpactPreviewResponse.DocumentDiffItem(
                        "REMOVED",
                        leftDoc.getDocumentName(),
                        leftDoc.isRequired(),
                        null,
                        "Removed from checklist (was " + (leftDoc.isRequired() ? "Required" : "Optional") + ")"));
            }
        }
        return diffs;
    }

    private List<String> describeChanges(ChecklistDocument leftDoc, ChecklistDocument rightDoc) {
        List<String> changes = new ArrayList<>();
        if (leftDoc.isRequired() != rightDoc.isRequired()) {
            changes.add((leftDoc.isRequired() ? "Required" : "Optional")
                    + " -> " + (rightDoc.isRequired() ? "Required" : "Optional"));
        }
        if (!Objects.equals(leftDoc.getAcceptedFormats(), rightDoc.getAcceptedFormats())) {
            changes.add("Formats: " + leftDoc.getAcceptedFormats() + " -> " + rightDoc.getAcceptedFormats());
        }
        if (leftDoc.getMaxFileSizeMb() != rightDoc.getMaxFileSizeMb()) {
            changes.add("Max size: " + leftDoc.getMaxFileSizeMb() + " MB -> " + rightDoc.getMaxFileSizeMb() + " MB");
        }
        if (leftDoc.isExpiryRequired() != rightDoc.isExpiryRequired()) {
            changes.add("Expiry required: " + leftDoc.isExpiryRequired() + " -> " + rightDoc.isExpiryRequired());
        }
        if (!Objects.equals(leftDoc.getDocumentName(), rightDoc.getDocumentName())) {
            changes.add("Renamed: " + leftDoc.getDocumentName() + " -> " + rightDoc.getDocumentName());
        }
        return changes;
    }

    private List<DocumentResponse> resolveFallbackDocuments() {
        return checklistRepository.findAll(ChecklistSpecification.filterBy("FALLBACK", null, null, null, null, null))
                .stream()
                .findFirst()
                .map(Checklist::getCurrentPublishedVersion)
                .map(ver -> checklistDocumentRepository.findByChecklistVersionIdWithDetails(ver.getId())
                        .stream()
                        .map(documentMapper::toDocumentResponse)
                        .toList())
                .orElse(List.of());
    }
}
