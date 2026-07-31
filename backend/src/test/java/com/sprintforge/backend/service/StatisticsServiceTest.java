package com.sprintforge.backend.service;

import com.sprintforge.backend.domain.entity.BugTask;
import com.sprintforge.backend.domain.entity.Project;
import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.entity.User;
import com.sprintforge.backend.domain.entity.UserStoryTask;
import com.sprintforge.backend.domain.enums.Priority;
import com.sprintforge.backend.domain.enums.Severity;
import com.sprintforge.backend.domain.enums.TaskStatus;
import com.sprintforge.backend.dto.TaskDtos.TaskStatisticsResponse;
import com.sprintforge.backend.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock
    private TaskRepository taskRepository;

    private StatisticsService statisticsService;
    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        statisticsService = new StatisticsService(taskRepository);
        alice = User.builder().username("alice").build();
        alice.setId(1L);
        bob = User.builder().username("bob").build();
        bob.setId(2L);
    }

    @Test
    void computeStatistics_regroupeCorrectementParStatutEtPriorite() {
        Task task1 = buildBug(TaskStatus.TODO, Priority.HIGH, alice, Severity.CRITICAL);
        Task task2 = buildBug(TaskStatus.IN_PROGRESS, Priority.HIGH, alice, Severity.MINOR);
        Task task3 = buildStory(TaskStatus.DONE, Priority.MEDIUM, bob, 5);

        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(task1, task2, task3));

        TaskStatisticsResponse stats = statisticsService.computeStatistics(1L);

        assertThat(stats.totalTasks()).isEqualTo(3);
        assertThat(stats.countByStatus()).containsEntry(TaskStatus.TODO, 1L);
        assertThat(stats.countByStatus()).containsEntry(TaskStatus.IN_PROGRESS, 1L);
        assertThat(stats.countByStatus()).containsEntry(TaskStatus.DONE, 1L);
        assertThat(stats.countByPriority()).containsEntry(Priority.HIGH, 2L);
    }

    @Test
    void computeStatistics_calculeLeTempsMoyenDeResolutionUniquementSurLesTachesTerminees() {
        Task terminee = buildStory(TaskStatus.DONE, Priority.LOW, alice, 3);
        terminee.setCreatedAt(Instant.now().minus(10, ChronoUnit.HOURS));
        terminee.setUpdatedAt(Instant.now());

        Task enCours = buildBug(TaskStatus.IN_PROGRESS, Priority.LOW, alice, Severity.MINOR);

        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(terminee, enCours));

        TaskStatisticsResponse stats = statisticsService.computeStatistics(2L);

        assertThat(stats.averageResolutionTimeHours()).isEqualTo(10.0);
    }

    @Test
    void computeStatistics_classeLesAssignesParNombreDeTachesDecroissant() {
        Task t1 = buildBug(TaskStatus.TODO, Priority.LOW, alice, Severity.MINOR);
        Task t2 = buildBug(TaskStatus.TODO, Priority.LOW, alice, Severity.MINOR);
        Task t3 = buildBug(TaskStatus.TODO, Priority.LOW, bob, Severity.MINOR);

        when(taskRepository.findByProjectId(3L)).thenReturn(List.of(t1, t2, t3));

        TaskStatisticsResponse stats = statisticsService.computeStatistics(3L);

        assertThat(stats.topAssignees()).hasSize(2);
        assertThat(stats.topAssignees().get(0)).isEqualTo("alice"); // 2 taches > 1 tache
    }

    @Test
    void computeStatistics_surAucuneTache_neLevePasEtRenvoieDesValeursNeutres() {
        when(taskRepository.findByProjectId(4L)).thenReturn(List.of());

        TaskStatisticsResponse stats = statisticsService.computeStatistics(4L);

        assertThat(stats.totalTasks()).isZero();
        assertThat(stats.averageResolutionTimeHours()).isZero();
        assertThat(stats.topAssignees()).isEmpty();
    }

    private Task buildBug(TaskStatus status, Priority priority, User assignee, Severity severity) {
        Task task = BugTask.builder()
                .title("Bug")
                .status(status)
                .priority(priority)
                .assignee(assignee)
                .severity(severity)
                .project(Project.builder().name("P").build())
                .build();
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        return task;
    }

    private Task buildStory(TaskStatus status, Priority priority, User assignee, int points) {
        Task task = UserStoryTask.builder()
                .title("Story")
                .status(status)
                .priority(priority)
                .assignee(assignee)
                .storyPoints(points)
                .project(Project.builder().name("P").build())
                .build();
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        return task;
    }
}
