package com.oudhtrade.admin.dto.response;

import java.util.List;
import java.util.UUID;

public record ImpactItem(
        UUID id,
        String country,
        String role,
        List<String> added,
        List<String> removed,
        List<String> resulting) {
}
