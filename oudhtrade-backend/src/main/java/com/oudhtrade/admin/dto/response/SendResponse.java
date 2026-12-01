package com.oudhtrade.admin.dto.response;

import java.util.List;

public record SendResponse(int sent, List<ChecklistResponse> checklists) {
}
