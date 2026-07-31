package com.sprintforge.desktop.model;

import java.time.Instant;

public final class ProjectModels {

    private ProjectModels() {
    }

    public record CreateProjectRequest(String name, String description) {
    }

    public record ProjectResponse(Long id, String name, String description, String ownerUsername,
                                   Instant createdAt, long taskCount) {
        @Override
        public String toString() {
            return name; // affichage direct dans les listes/combobox JavaFX
        }
    }
}
