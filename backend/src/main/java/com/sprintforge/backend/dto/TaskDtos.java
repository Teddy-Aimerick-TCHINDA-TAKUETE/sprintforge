package com.sprintforge.backend.dto;

import com.sprintforge.backend.domain.enums.Priority;
import com.sprintforge.backend.domain.enums.Severity;
import com.sprintforge.backend.domain.enums.TaskStatus;
import com.sprintforge.backend.domain.enums.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * DTOs lies aux taches. {@code CreateTaskRequest} est volontairement un DTO
 * "large" portant les champs de tous les sous-types possibles (severite, valeur
 * business, points d'histoire...) : c'est {@code TaskFactory} qui, cote serveur,
 * ne retient que les champs pertinents pour le {@link TaskType} demande. Cette
 * approche garde le contrat API simple (un seul endpoint de creation) au prix
 * d'un DTO plus verbeux - un compromis documente dans le README comme piste
 * d'evolution (serialisation polymorphe Jackson en alternative).
 */
public final class TaskDtos {

    private TaskDtos() {
    }

    public record CreateTaskRequest(
            @NotBlank(message = "Le titre est obligatoire")
            String title,

            String description,

            @NotNull(message = "Le projet est obligatoire")
            Long projectId,

            String assigneeUsername,

            @NotNull(message = "Le type de tache est obligatoire")
            TaskType type,

            Priority priority,

            // Champs specifiques BUG
            Severity severity,
            String stepsToReproduce,

            // Champ specifique FEATURE
            Integer businessValue,

            // Champs specifiques USER_STORY
            Integer storyPoints,
            String acceptanceCriteria
    ) {
    }

    public record UpdateTaskStatusRequest(
            @NotNull(message = "Le nouveau statut est obligatoire")
            TaskStatus newStatus
    ) {
    }

    public record TaskResponse(
            Long id,
            String type,
            String title,
            String description,
            TaskStatus status,
            Priority priority,
            Long projectId,
            String projectName,
            String assigneeUsername,
            int effortScore,
            Instant createdAt,
            Instant updatedAt,
            Map<String, Object> extraFields
    ) {
    }

    public record TaskStatisticsResponse(
            long totalTasks,
            Map<TaskStatus, Long> countByStatus,
            Map<Priority, Long> countByPriority,
            double averageResolutionTimeHours,
            List<String> topAssignees,
            long totalEffortScore
    ) {
    }
}
