package com.sprintforge.backend.service;

import com.sprintforge.backend.domain.entity.BugTask;
import com.sprintforge.backend.domain.entity.FeatureTask;
import com.sprintforge.backend.domain.entity.Project;
import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.entity.User;
import com.sprintforge.backend.domain.entity.UserStoryTask;
import com.sprintforge.backend.domain.enums.Priority;
import com.sprintforge.backend.domain.enums.Severity;
import com.sprintforge.backend.dto.TaskDtos.CreateTaskRequest;
import org.springframework.stereotype.Component;

/**
 * Fabrique responsable de la construction de la bonne sous-classe de {@link Task}
 * a partir d'un {@link CreateTaskRequest}. Centraliser ce choix ici (pattern Factory)
 * evite de disperser un {@code if/else} sur le type dans le service ou le controleur.
 * <p>
 * L'expression {@code switch} (Java 14+, sans "fall-through" et exhaustive sur
 * l'enum {@code TaskType}) remplace avantageusement un ancien {@code switch} instruction.
 */
@Component
public class TaskFactory {

    public Task createTask(CreateTaskRequest request, Project project, User assignee) {
        Task task = switch (request.type()) {
            case BUG -> BugTask.builder()
                    .severity(request.severity() != null ? request.severity() : Severity.MINOR)
                    .stepsToReproduce(request.stepsToReproduce())
                    .build();
            case FEATURE -> FeatureTask.builder()
                    .businessValue(request.businessValue())
                    .build();
            case USER_STORY -> UserStoryTask.builder()
                    .storyPoints(request.storyPoints())
                    .acceptanceCriteria(request.acceptanceCriteria())
                    .build();
        };

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority() != null ? request.priority() : Priority.MEDIUM);
        task.setProject(project);
        task.setAssignee(assignee);
        return task;
    }
}
