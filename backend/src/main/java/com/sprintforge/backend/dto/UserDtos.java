package com.sprintforge.backend.dto;

import com.sprintforge.backend.domain.enums.Role;
import jakarta.validation.constraints.NotNull;

/** DTOs lies a la gestion des utilisateurs. */
public final class UserDtos {

    private UserDtos() {
    }

    public record UserResponse(
            Long id,
            String username,
            String email,
            Role role
    ) {
    }

    public record ChangeRoleRequest(
            @NotNull(message = "Le nouveau role est obligatoire")
            Role role
    ) {
    }
}
