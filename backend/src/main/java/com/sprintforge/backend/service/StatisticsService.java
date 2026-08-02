package com.sprintforge.backend.service;

import com.sprintforge.backend.annotation.LogExecutionTime;
import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.enums.Priority;
import com.sprintforge.backend.domain.enums.TaskStatus;
import com.sprintforge.backend.dto.TaskDtos.TaskStatisticsResponse;
import com.sprintforge.backend.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Calcule des indicateurs d'avancement projet a partir des taches en base.
 * <p>
 * Concentre volontairement l'essentiel de l'usage de l'API Stream du projet :
 * {@code groupingBy}, {@code counting}, {@code mapToLong/average}, tri sur les
 * valeurs d'une {@code Map.Entry}, et reduction ({@code mapToInt().sum()}).
 * Tout est calcule en memoire sur la liste dejà chargee : pour un tres grand
 * volume de taches, ces agregations migreraient vers des requetes JPQL
 * dediees - une piste documentee dans le plan de developpement.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private static final int TOP_ASSIGNEES_LIMIT = 3;

    private final TaskRepository taskRepository;

    @LogExecutionTime("Calcul des statistiques de projet")
    public TaskStatisticsResponse computeStatistics(Long projectId) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);

        Map<TaskStatus, Long> countByStatus = tasks.stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));

        Map<Priority, Long> countByPriority = tasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));

        double averageResolutionTimeHours = tasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.DONE)
                .mapToLong(task -> Duration.between(task.getCreatedAt(), task.getUpdatedAt()).toHours())
                .average()
                .orElse(0.0);

        List<String> topAssignees = tasks.stream()
                .filter(task -> task.getAssignee() != null)
                .collect(Collectors.groupingBy(task -> task.getAssignee().getUsername(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(TOP_ASSIGNEES_LIMIT)
                .map(Map.Entry::getKey)
                .toList();

        long totalEffortScore = tasks.stream()
                .mapToInt(Task::computeEffortScore)
                .sum();

        return new TaskStatisticsResponse(
                tasks.size(),
                countByStatus,
                countByPriority,
                averageResolutionTimeHours,
                topAssignees,
                totalEffortScore
        );
    }
}
