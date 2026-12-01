package com.oudhtrade.admin.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.entity.Checklist;
import com.oudhtrade.admin.enums.ChecklistStatus;
import com.oudhtrade.admin.exception.BadRequestException;
import com.oudhtrade.admin.mapper.ChecklistMapper;
import com.oudhtrade.admin.repository.ChecklistRepository;
import com.oudhtrade.admin.service.HistoryService;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChangeServiceImplTest {

    @Mock private ChecklistRepository checklistRepository;
    @Mock private ChecklistMapper checklistMapper;
    @Mock private HistoryService historyService;

    @Test
    void sendSubmitsEveryUnsentDraftAndRecordsHistory() {
        Checklist first = unsentDraft();
        Checklist second = unsentDraft();
        when(checklistRepository.findAll()).thenReturn(List.of(first, second));
        when(checklistRepository.save(first)).thenReturn(first);
        when(checklistRepository.save(second)).thenReturn(second);
        when(checklistMapper.toResponse(first)).thenReturn(response());
        when(checklistMapper.toResponse(second)).thenReturn(response());

        var response = new ChangeServiceImpl(checklistRepository, checklistMapper, historyService).send();

        assertEquals(2, response.sent());
        assertEquals(2, response.checklists().size());
        verify(first).setStatus(ChecklistStatus.WAITING);
        verify(first).setSubmitted(true);
        verify(second).setStatus(ChecklistStatus.WAITING);
        verify(historyService).record("System", "Sent 2 checklist change(s) for approval.");
    }

    @Test
    void sendRejectsWhenNoDraftsExist() {
        when(checklistRepository.findAll()).thenReturn(List.of());

        assertThrows(BadRequestException.class,
                () -> new ChangeServiceImpl(checklistRepository, checklistMapper, historyService).send());
    }

    private Checklist unsentDraft() {
        Checklist checklist = mock(Checklist.class);
        when(checklist.isHasDraft()).thenReturn(true);
        when(checklist.isSubmitted()).thenReturn(false);
        return checklist;
    }

    private ChecklistResponse response() {
        return new ChecklistResponse(UUID.randomUUID(), "India", "Seller", "Sellers", "Condition", "All",
                "waiting", "Waiting for approval", null, "0", List.of(), true, true, List.of("Document"));
    }
}
