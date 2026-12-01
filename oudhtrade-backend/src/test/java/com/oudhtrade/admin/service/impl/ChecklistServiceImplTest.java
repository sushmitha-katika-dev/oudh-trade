package com.oudhtrade.admin.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.oudhtrade.admin.dto.request.DraftRequest;
import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.entity.Checklist;
import com.oudhtrade.admin.entity.ChecklistDocument;
import com.oudhtrade.admin.entity.DraftDocument;
import com.oudhtrade.admin.enums.ChecklistStatus;
import com.oudhtrade.admin.exception.InvalidStateException;
import com.oudhtrade.admin.mapper.ChecklistMapper;
import com.oudhtrade.admin.repository.ChecklistRepository;
import com.oudhtrade.admin.service.HistoryService;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChecklistServiceImplTest {
    private static final UUID CHECKLIST_ID = UUID.randomUUID();

    @Mock private ChecklistRepository checklistRepository;
    @Mock private ChecklistMapper checklistMapper;
    @Mock private HistoryService historyService;

    private Checklist checklist;
    private ChecklistServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ChecklistServiceImpl(checklistRepository, checklistMapper, historyService);
        checklist = mock(Checklist.class);
        when(checklist.getId()).thenReturn(CHECKLIST_ID);
        when(checklist.getStatus()).thenReturn(ChecklistStatus.PUBLISHED);
        when(checklist.getDocuments()).thenReturn(new LinkedHashSet<>());
        when(checklist.getDraftDocuments()).thenReturn(new LinkedHashSet<>());
        when(checklistRepository.findById(CHECKLIST_ID)).thenReturn(Optional.of(checklist));
        when(checklistRepository.save(checklist)).thenReturn(checklist);
        when(checklistMapper.toResponse(checklist)).thenReturn(new ChecklistResponse(
                CHECKLIST_ID, "India", "Seller", "Sellers", "Co-operative or producer company", "All",
                "published", "Published v4", null, "0", List.of(), false, false, List.of()));
    }

    @Test
    void savingChangedDocumentsCreatesDraft() {
        ChecklistResponse response = service.saveDraft(CHECKLIST_ID, new DraftRequest(List.of("GST certificate", "PAN card")));

        assertEquals("published", response.status());
        verify(checklist).setHasDraft(true);
        assertEquals(List.of("GST certificate", "PAN card"), checklist.getDraftDocuments().stream()
                .sorted(java.util.Comparator.comparingInt(DraftDocument::getDisplayOrder))
                .map(DraftDocument::getName).toList());
        verify(checklistRepository).save(checklist);
    }

    @Test
    void savingSameDocumentsClearsDraft() {
        ChecklistDocument liveDocument = new ChecklistDocument(checklist, "GST certificate", 1);
        checklist.getDocuments().add(liveDocument);
        checklist.getDraftDocuments().add(new DraftDocument(checklist, "Old draft", 1));
        when(checklist.isHasDraft()).thenReturn(true);

        service.saveDraft(CHECKLIST_ID, new DraftRequest(List.of("GST certificate")));

        assertTrue(checklist.getDraftDocuments().isEmpty());
        verify(checklist).setHasDraft(false);
        verify(checklist).setSubmitted(false);
    }

    @Test
    void waitingChecklistCannotBeEdited() {
        when(checklist.getStatus()).thenReturn(ChecklistStatus.WAITING);

        assertThrows(InvalidStateException.class,
                () -> service.saveDraft(CHECKLIST_ID, new DraftRequest(List.of("New document"))));
    }

    @Test
    void approvePublishesDraftAndRecordsHistory() {
        when(checklist.getStatus()).thenReturn(ChecklistStatus.WAITING);
        when(checklist.isSubmitted()).thenReturn(true);
        when(checklist.getVersionNumber()).thenReturn(2);
        when(checklist.getCountry()).thenReturn("Saudi Arabia");
        checklist.getDraftDocuments().add(new DraftDocument(checklist, "Commercial registration", 1));
        checklist.getDraftDocuments().add(new DraftDocument(checklist, "VAT certificate", 2));
        when(checklistMapper.toResponse(checklist)).thenReturn(new ChecklistResponse(
                CHECKLIST_ID, "Saudi Arabia", "Buyer business", "Buyers", "Co-operative or producer company",
                "All", "published", "Published v3", "1 Dec 2026, 10:00 IST", "0", List.of(), false, false, List.of()));

        ChecklistResponse response = service.approve(CHECKLIST_ID);

        assertEquals("Published v3", response.statusLabel());
        assertEquals(2, checklist.getDocuments().size());
        assertTrue(checklist.getDraftDocuments().isEmpty());
        verify(checklist).setVersionNumber(3);
        verify(checklist).setPublishedVersion(3);
        verify(checklist).setStatus(ChecklistStatus.PUBLISHED);
        verify(checklist).setLastPublished(org.mockito.ArgumentMatchers.any(Instant.class));
        verify(historyService).record(eq("System"), eq("Approved Saudi Arabia checklist as Published v3."));
    }

    @Test
    void approveRejectsChecklistNotWaitingForApproval() {
        assertThrows(InvalidStateException.class, () -> service.approve(CHECKLIST_ID));
        assertFalse(checklist.isSubmitted());
    }
}
