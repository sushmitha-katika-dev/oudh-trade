package com.oudhtrade.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record DocumentRequest(
        @NotNull(message = "Document type is required")
        UUID documentTypeId,

        @NotBlank(message = "Document name is required")
        String documentName,

        String documentTypeLabel,

        String description,

        boolean required,

        @NotBlank(message = "Accepted file formats are required")
        String acceptedFormats,

        @Min(value = 1, message = "Maximum file size must be at least 1 MB")
        @Max(value = 100, message = "Maximum file size cannot exceed 100 MB")
        int maxFileSizeMb,

        boolean expiryRequired,

        UUID applicableCountryId,

        UUID applicableRoleId,

        @Min(value = 1, message = "Display order must be positive")
        int displayOrder
) {
}
