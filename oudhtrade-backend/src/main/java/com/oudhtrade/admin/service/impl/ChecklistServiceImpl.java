package com.oudhtrade.admin.service.impl;

import com.oudhtrade.admin.dto.request.DraftRequest;
import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.dto.response.FilterOptionsResponse;
import com.oudhtrade.admin.entity.Checklist;
import com.oudhtrade.admin.entity.ChecklistDocument;
import com.oudhtrade.admin.entity.DraftDocument;
import com.oudhtrade.admin.enums.ChecklistStatus;
import com.oudhtrade.admin.exception.InvalidStateException;
import com.oudhtrade.admin.exception.ResourceNotFoundException;
import com.oudhtrade.admin.mapper.ChecklistMapper;
import com.oudhtrade.admin.repository.ChecklistRepository;
import com.oudhtrade.admin.service.ChecklistService;
import com.oudhtrade.admin.service.HistoryService;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChecklistServiceImpl implements ChecklistService {
    private final ChecklistRepository checklistRepository;
    private final ChecklistMapper checklistMapper;
    private final HistoryService historyService;

    public ChecklistServiceImpl(
            ChecklistRepository checklistRepository,
            ChecklistMapper checklistMapper,
            HistoryService historyService) {
        this.checklistRepository = checklistRepository;
        this.checklistMapper = checklistMapper;
        this.historyService = historyService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChecklistResponse> findAll(String country, String roleCategory, String condition, String region) {
        return checklistRepository.findAll().stream()
                .filter(checklist -> matches(checklist.getCountry(), country))
                .filter(checklist -> matches(checklist.getRoleCategory(), roleCategory))
                .filter(checklist -> matches(checklist.getConditionName(), condition))
                .filter(checklist -> matches(checklist.getRegion(), region))
                .map(checklistMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChecklistResponse findById(UUID id) {
        return checklistMapper.toResponse(requireChecklist(id));
    }

    @Override
    @Transactional
    public ChecklistResponse saveDraft(UUID id, DraftRequest request) {
        Checklist checklist = requireChecklist(id);
        assertEditable(checklist);

        List<String> documents = request.documents();
        List<String> liveDocuments = orderedNames(checklist.getDocuments().stream()
                .map(ChecklistDocument::getName).toList());
        if (liveDocuments.equals(documents)) {
            checklist.getDraftDocuments().clear();
            checklist.setHasDraft(false);
            checklist.setSubmitted(false);
            return checklistMapper.toResponse(checklistRepository.save(checklist));
        }

        checklist.getDraftDocuments().clear();
        for (int i = 0; i < documents.size(); i++) {
            checklist.getDraftDocuments().add(new DraftDocument(checklist, documents.get(i), i + 1));
        }
        checklist.setHasDraft(true);
        checklist.setSubmitted(false);
        return checklistMapper.toResponse(checklistRepository.save(checklist));
    }

    @Override
    @Transactional
    public ChecklistResponse deleteDraft(UUID id) {
        Checklist checklist = requireChecklist(id);
        assertEditable(checklist);
        checklist.getDraftDocuments().clear();
        checklist.setHasDraft(false);
        checklist.setSubmitted(false);
        if (checklist.getStatus() == ChecklistStatus.DRAFT) {
            checklist.setStatus(ChecklistStatus.FALLBACK);
        }
        return checklistMapper.toResponse(checklistRepository.save(checklist));
    }

    @Override
    @Transactional
    public ChecklistResponse approve(UUID id) {
        Checklist checklist = requireChecklist(id);
        if (checklist.getStatus() != ChecklistStatus.WAITING || !checklist.isSubmitted()) {
            throw new InvalidStateException("Only a checklist waiting for approval can be approved.");
        }

        List<String> documents = checklist.getDraftDocuments().stream()
                .sorted(java.util.Comparator.comparingInt(DraftDocument::getDisplayOrder))
                .map(DraftDocument::getName)
                .toList();
        checklist.getDocuments().clear();
        for (int i = 0; i < documents.size(); i++) {
            checklist.getDocuments().add(new ChecklistDocument(checklist, documents.get(i), i + 1));
        }
        checklist.getDraftDocuments().clear();
        checklist.setHasDraft(false);
        checklist.setSubmitted(false);
        int nextVersion = checklist.getVersionNumber() + 1;
        checklist.setVersionNumber(nextVersion);
        checklist.setPublishedVersion(nextVersion);
        checklist.setStatus(ChecklistStatus.PUBLISHED);
        checklist.setLastPublished(Instant.now());
        Checklist saved = checklistRepository.save(checklist);
        historyService.record("System", "Approved " + saved.getCountry() + " checklist as Published v" + nextVersion + ".");
        return checklistMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FilterOptionsResponse getFilterOptions() {
        List<Checklist> checklists = checklistRepository.findAll();
        return new FilterOptionsResponse(
                distinctSorted(checklists, Checklist::getCountry),
                distinctSorted(checklists, Checklist::getRoleCategory),
                distinctSorted(checklists, Checklist::getConditionName),
                distinctSorted(checklists, Checklist::getRegion));
    }

    private Checklist requireChecklist(UUID id) {
        return checklistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist not found."));
    }

    private void assertEditable(Checklist checklist) {
        if (checklist.getStatus() == ChecklistStatus.WAITING || checklist.isSubmitted()) {
            throw new InvalidStateException("A checklist waiting for approval cannot be edited or discarded.");
        }
    }

    private boolean matches(String value, String filter) {
        return filter == null || filter.isBlank() || filter.equalsIgnoreCase("All")
                || value.equalsIgnoreCase(filter);
    }

    private List<String> orderedNames(List<String> names) {
        return List.copyOf(names);
    }

    private List<String> distinctSorted(List<Checklist> checklists, Function<Checklist, String> getter) {
        return checklists.stream().map(getter).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }
}
