package com.oudhtrade.admin.dto.response;

import java.util.UUID;

public record HistoryResponse(UUID id, String at, String actor, String message) {
}
