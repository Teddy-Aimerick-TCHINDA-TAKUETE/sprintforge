package com.sprintforge.backend.service;

import com.sprintforge.backend.domain.entity.Project;
import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.entity.UserStoryTask;
import com.sprintforge.backend.domain.enums.Priority;
import com.sprintforge.backend.domain.enums.TaskStatus;
import com.sprintforge.backend.domain.enums.TaskType;
import com.sprintforge.backend.dto.TaskDtos.CreateTaskRequest;
import com.sprintforge.backend.dto.TaskDtos.TaskResponse;
import com.sprintforge.backend.event.DomainEvent;
import com.sprintforge.backend.exception.InvalidStateTransitionException;
import com.sprintforge.backend.exception.ResourceNotFoundException;
import com.sprintforge.backend.mapper.TaskMapper;
import com.sprintforge.backend.repository.CommentRepository;
import com.sprintforge.backend.repository.ProjectRepository;
import com.sprintforge.backend.repository.TaskRepository;
import com.sprintforge.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifie la logique metier de {@link TaskService} en isolation totale de la
 * base de donnees, grace a des doublures Mockito pour chaque repository.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CommentRepository commentRepository;
    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    private TaskService taskService;

    private Project sampleProject;

    @BeforeEach
    void setUp() {
        TaskFactory taskFactory = new TaskFactory();
        TaskMapper taskMapper = new TaskMapper();
        taskService = new TaskService(taskRepository, projectRepository, userRepository,
                commentRepository, taskFactory, taskMapper, eventPublisher);

        sampleProject = Project.builder().name("Projet Test").build();
        sampleProject.setId(1L);
    }

    @Test
    void createTask_construitLaSousClasseCorrespondantAuType() {
        var request = new CreateTaskRequest(
                "Ma user story", "description", 1L, null,
                TaskType.USER_STORY, Priority.HIGH,
                null, null, null,
                8, "Criteres d'acceptation");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(42L);
            return task;
        });

        TaskResponse response = taskService.createTask(request);

        assertThat(response.type()).isEqualTo("USER_STORY");
        assertThat(response.title()).isEqualTo("Ma user story");
        assertThat(response.extraFields()).containsEntry("storyPoints", 8);
        verify(eventPublisher).publishEvent(any(DomainEvent.TaskCreatedEvent.class));
    }

    @Test
    void createTask_leveUneExceptionSiLeProjetNExistePas() {
        var request = new CreateTaskRequest(
                "titre", "desc", 999L, null, TaskType.BUG, Priority.LOW,
                null, null, null, null, null);

        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_refuseUneTransitionInterdite() {
        UserStoryTask task = UserStoryTask.builder()
                .title("Tache terminee")
                .status(TaskStatus.DONE)
                .priority(Priority.MEDIUM)
                .project(sampleProject)
                .build();
        task.setId(7L);

        when(taskRepository.findById(7L)).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.updateStatus(7L, TaskStatus.IN_PROGRESS))
                .isInstanceOf(InvalidStateTransitionException.class)
                .hasMessageContaining("Transition invalide");
    }

    @Test
    void updateStatus_accepteUneTransitionValideEtPublieUnEvenement() {
        UserStoryTask task = UserStoryTask.builder()
                .title("Tache en cours")
                .status(TaskStatus.TODO)
                .priority(Priority.MEDIUM)
                .project(sampleProject)
                .build();
        task.setId(8L);

        when(taskRepository.findById(8L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse response = taskService.updateStatus(8L, TaskStatus.IN_PROGRESS);

        assertThat(response.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        verify(eventPublisher).publishEvent(any(DomainEvent.TaskStatusChangedEvent.class));
    }

    @Test
    void deleteTask_leveUneExceptionSiIntrouvable() {
        when(taskRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(123L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
