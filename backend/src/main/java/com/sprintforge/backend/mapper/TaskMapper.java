package com.sprintforge.backend.mapper;

import com.sprintforge.backend.domain.entity.BugTask;
import com.sprintforge.backend.domain.entity.FeatureTask;
import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.entity.UserStoryTask;
import com.sprintforge.backend.dto.TaskDtos.TaskResponse;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Traduit les entites {@link Task} (et sous-types) vers leur DTO de reponse.
 * <p>
 * Le {@code switch} sur le type scelle... non applicable ici puisque {@code Task}
 * n'est pas {@code sealed} (une entite JPA proxyable ne doit pas l'etre, voir le
 * commentaire de {@code Task}) : le {@code default} reste donc necessaire, mais le
 * pattern matching sur les sous-types concrets ({@code case BugTask b -> ...}) est
 * bien une fonctionnalite moderne du langage (Java 21, JEP 441).
 */
@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {
        Map<String, Object> extraFields = switch (task) {
            case BugTask b -> Map.of(
                    "severity", b.getSeverity(),
                    "stepsToReproduce", b.getStepsToReproduce() != null ? b.getStepsToReproduce() : ""
            );
            case FeatureTask f -> Map.of(
                    "businessValue", f.getBusinessValue() != null ? f.getBusinessValue() : 0
            );
            case UserStoryTask u -> Map.of(
                    "storyPoints", u.getStoryPoints() != null ? u.getStoryPoints() : 0,
                    "acceptanceCriteria", u.getAcceptanceCriteria() != null ? u.getAcceptanceCriteria() : ""
            );
            default -> Map.of();
        };

        return new TaskResponse(
                task.getId(),
                task.getTaskType(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getProject().getId(),
                task.getProject().getName(),
                task.getAssignee() != null ? task.getAssignee().getUsername() : null,
                task.computeEffortScore(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                extraFields
        );
    }
}
