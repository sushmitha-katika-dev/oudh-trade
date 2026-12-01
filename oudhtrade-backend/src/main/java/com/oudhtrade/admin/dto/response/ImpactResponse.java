package com.oudhtrade.admin.dto.response;

import java.util.List;

public record ImpactResponse(int changeCount, List<ImpactItem> items) {
}
