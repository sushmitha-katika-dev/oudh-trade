package com.oudhtrade.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record ChecklistRequest(
        @NotNull(message = "Country is required")
        UUID countryId,

        @NotNull(message = "Role is required")
        UUID roleId,

        UUID regionId,

        UUID conditionId,

        String changeSummary,

        @Valid
        List<DocumentRequest> documents
) {
}
