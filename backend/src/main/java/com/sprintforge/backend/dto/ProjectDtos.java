package com.sprintforge.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/** DTOs lies a la gestion des projets. */
public final class ProjectDtos {

    private ProjectDtos() {
    }

    public record CreateProjectRequest(
            @NotBlank(message = "Le nom du projet est obligatoire")
            @Size(max = 100, message = "Le nom du projet ne doit pas depasser 100 caracteres")
            String name,

            @Size(max = 2000, message = "La description ne doit pas depasser 2000 caracteres")
            String description
    ) {
    }

    public record ProjectResponse(
            Long id,
            String name,
            String description,
            String ownerUsername,
            Instant createdAt,
            long taskCount
    ) {
    }
}
