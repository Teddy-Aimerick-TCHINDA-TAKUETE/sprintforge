package com.sprintforge.desktop.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class TaskModels {

    private TaskModels() {
    }

    public enum TaskType { BUG, FEATURE, USER_STORY }

    public enum TaskStatus { TODO, IN_PROGRESS, IN_REVIEW, DONE, CANCELLED }

    public enum Priority { LOW, MEDIUM, HIGH, CRITICAL }

    public enum Severity { MINOR, MAJOR, CRITICAL, BLOCKER }

    public record CreateTaskRequest(
            String title,
            String description,
            Long projectId,
            String assigneeUsername,
            TaskType type,
            Priority priority,
            Severity severity,
            String stepsToReproduce,
            Integer businessValue,
            Integer storyPoints,
            String acceptanceCriteria
    ) {
    }

    public record UpdateTaskStatusRequest(TaskStatus newStatus) {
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

    public record CreateCommentRequest(String content) {
    }

    public record CommentResponse(Long id, String content, String authorUsername, Instant createdAt) {
    }
}
