package com.oudhtrade.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentTypeRequest(
        @NotBlank(message = "Document code is required")
        @Size(max = 60, message = "Code must not exceed 60 characters")
        String code,

        @NotBlank(message = "Document name is required")
        @Size(max = 160, message = "Name must not exceed 160 characters")
        String name,

        @NotBlank(message = "Category is required")
        @Size(max = 80, message = "Category must not exceed 80 characters")
        String category,

        String description,

        @NotBlank(message = "Supported file formats are required")
        @Size(max = 120, message = "Supported formats must not exceed 120 characters")
        String supportedFormats,

        @Min(value = 1, message = "Max file size must be at least 1 MB")
        @Max(value = 100, message = "Max file size cannot exceed 100 MB")
        int defaultMaxFileSizeMb,

        boolean defaultExpiryRequired,

        boolean active
) {
}
