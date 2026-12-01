package com.oudhtrade.admin.mapper;

import com.oudhtrade.admin.dto.response.HistoryResponse;
import com.oudhtrade.admin.entity.HistoryEntry;
import com.oudhtrade.admin.util.DateUtil;
import org.springframework.stereotype.Component;

@Component
public class HistoryMapper {
    public HistoryResponse toResponse(HistoryEntry entry) {
        return new HistoryResponse(
                entry.getId(),
                DateUtil.formatIst(entry.getOccurredAt()),
                entry.getActor(),
                entry.getMessage());
    }
}
