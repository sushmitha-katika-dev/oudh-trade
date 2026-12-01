package com.oudhtrade.dto.response;

import com.oudhtrade.enums.DocumentRequirement;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        UUID documentTypeId,
        String documentName,
        String documentTypeLabel,
        String description,
        DocumentRequirement requirement,
        boolean required,
        String acceptedFormats,
        int maxFileSizeMb,
        boolean expiryRequired,
        UUID applicableCountryId,
        String applicableCountryName,
        UUID applicableRoleId,
        String applicableRoleName,
        int displayOrder
) {
}
