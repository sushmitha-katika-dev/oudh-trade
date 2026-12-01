package com.oudhtrade.dto.response;

import com.oudhtrade.enums.UserRole;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        UserRole role,
        String displayRole,
        String initials,
        boolean canEdit,
        boolean canApprove
) {
}
