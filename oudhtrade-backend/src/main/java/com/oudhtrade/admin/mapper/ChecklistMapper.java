package com.oudhtrade.admin.mapper;

import com.oudhtrade.admin.dto.response.ChecklistResponse;
import com.oudhtrade.admin.entity.Checklist;
import com.oudhtrade.admin.util.DateUtil;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ChecklistMapper {
    public ChecklistResponse toResponse(Checklist checklist) {
        return new ChecklistResponse(
                checklist.getId(),
                checklist.getCountry(),
                checklist.getRole(),
                checklist.getRoleCategory(),
                checklist.getConditionName(),
                checklist.getRegion(),
                checklist.getStatus().name().toLowerCase(Locale.ROOT),
                statusLabel(checklist),
                checklist.getLastPublished() == null ? "—" : DateUtil.formatIst(checklist.getLastPublished()),
                checklist.getOpenCases(),
                checklist.getDocuments().stream().map(document -> document.getName()).toList(),
                checklist.isHasDraft(),
                checklist.isSubmitted(),
                checklist.getDraftDocuments().stream().map(document -> document.getName()).toList());
    }

    private String statusLabel(Checklist checklist) {
        return switch (checklist.getStatus()) {
            case PUBLISHED -> "Published v" + checklist.getPublishedVersion();
            case WAITING -> "Waiting for approval";
            case DRAFT -> "Draft";
            case FALLBACK -> "Uses fallback";
        };
    }
}
