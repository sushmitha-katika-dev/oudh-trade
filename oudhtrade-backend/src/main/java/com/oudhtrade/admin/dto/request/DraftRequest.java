package com.oudhtrade.admin.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record DraftRequest(
        @NotNull(message = "documents is required.")
        @Size(max = 30, message = "documents must contain no more than 30 items.")
        List<@NotBlank(message = "Document names cannot be blank.")
             @Size(min = 1, max = 100, message = "Document names must be 1 to 100 characters.") String> documents) {
}
