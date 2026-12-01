package com.oudhtrade.admin.service.impl;

import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.dto.response.ImpactItem;
import com.oudhtrade.admin.dto.response.ImpactResponse;
import com.oudhtrade.admin.dto.response.SendResponse;
import com.oudhtrade.admin.entity.Checklist;
import com.oudhtrade.admin.enums.ChecklistStatus;
import com.oudhtrade.admin.exception.BadRequestException;
import com.oudhtrade.admin.mapper.ChecklistMapper;
import com.oudhtrade.admin.repository.ChecklistRepository;
import com.oudhtrade.admin.service.ChangeService;
import com.oudhtrade.admin.service.HistoryService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangeServiceImpl implements ChangeService {
    private final ChecklistRepository checklistRepository;
    private final ChecklistMapper checklistMapper;
    private final HistoryService historyService;

    public ChangeServiceImpl(
            ChecklistRepository checklistRepository,
            ChecklistMapper checklistMapper,
            HistoryService historyService) {
        this.checklistRepository = checklistRepository;
        this.checklistMapper = checklistMapper;
        this.historyService = historyService;
    }

    @Override
    @Transactional(readOnly = true)
    public ImpactResponse preview() {
        List<ImpactItem> items = checklistRepository.findAll().stream()
                .filter(checklist -> checklist.isHasDraft() && !checklist.isSubmitted())
                .map(this::toImpactItem)
                .toList();
        return new ImpactResponse(items.size(), items);
    }

    @Override
    @Transactional
    public SendResponse send() {
        List<Checklist> unsent = checklistRepository.findAll().stream()
                .filter(checklist -> checklist.isHasDraft() && !checklist.isSubmitted())
                .toList();
        if (unsent.isEmpty()) {
            throw new BadRequestException("There are no draft changes to send.");
        }
        List<ChecklistResponse> sentChecklists = new ArrayList<>();
        for (Checklist checklist : unsent) {
            checklist.setStatus(ChecklistStatus.WAITING);
            checklist.setSubmitted(true);
            sentChecklists.add(checklistMapper.toResponse(checklistRepository.save(checklist)));
        }
        historyService.record("System", "Sent " + unsent.size() + " checklist change(s) for approval.");
        return new SendResponse(unsent.size(), sentChecklists);
    }

    private ImpactItem toImpactItem(Checklist checklist) {
        List<String> current = checklist.getDocuments().stream()
                .sorted(java.util.Comparator.comparingInt(document -> document.getDisplayOrder()))
                .map(document -> document.getName()).toList();
        List<String> resulting = checklist.getDraftDocuments().stream()
                .sorted(java.util.Comparator.comparingInt(document -> document.getDisplayOrder()))
                .map(document -> document.getName()).toList();
        List<String> added = resulting.stream().filter(name -> !current.contains(name)).toList();
        List<String> removed = current.stream().filter(name -> !resulting.contains(name)).toList();
        return new ImpactItem(checklist.getId(), checklist.getCountry(), checklist.getRole(), added, removed, resulting);
    }
}
