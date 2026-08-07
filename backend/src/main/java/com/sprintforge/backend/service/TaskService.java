package com.sprintforge.backend.service;

import java.time.Instant;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sprintforge.backend.annotation.LogExecutionTime;
import com.sprintforge.backend.domain.entity.Comment;
import com.sprintforge.backend.domain.entity.Project;
import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.entity.User;
import com.sprintforge.backend.domain.enums.TaskStatus;
import com.sprintforge.backend.dto.CommentDtos.CommentResponse;
import com.sprintforge.backend.dto.CommentDtos.CreateCommentRequest;
import com.sprintforge.backend.dto.TaskDtos.CreateTaskRequest;
import com.sprintforge.backend.dto.TaskDtos.TaskResponse;
import com.sprintforge.backend.event.DomainEvent;
import com.sprintforge.backend.exception.ResourceNotFoundException;
import com.sprintforge.backend.mapper.TaskMapper;
import com.sprintforge.backend.repository.CommentRepository;
import com.sprintforge.backend.repository.ProjectRepository;
import com.sprintforge.backend.repository.TaskRepository;
import com.sprintforge.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Coeur de la logique metier liee aux taches : creation (via {@link TaskFactory}),
 * transitions de statut, assignation, commentaires. Publie un {@link DomainEvent}
 * a chaque evenement significatif plutot que d'appeler directement les notifications,
 * ce qui decouple totalement la couche metier de ses effets de bord.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final TaskFactory taskFactory;
    private final TaskMapper taskMapper;
    private final ApplicationEventPublisher eventPublisher;

    @LogExecutionTime("Creation d'une tache")
    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        Project project = projectRepository.findById(request.projectId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet", request.projectId()));

        User assignee = null;
        if (request.assigneeUsername() != null && !request.assigneeUsername().isBlank()) {
            assignee = userRepository.findByUsername(request.assigneeUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", request.assigneeUsername()));
        }

        Task task = taskFactory.createTask(request, project, assignee);
        Task saved = taskRepository.save(task);

        eventPublisher.publishEvent(new DomainEvent.TaskCreatedEvent(saved.getId(), saved.getTitle(), Instant.now()));
        if (assignee != null) {
            eventPublisher.publishEvent(
                    new DomainEvent.TaskAssignedEvent(saved.getId(), assignee.getUsername(), Instant.now()));
        }

        return taskMapper.toResponse(saved);
    }

    public TaskResponse getTaskById(Long id) {
        return taskMapper.toResponse(findTaskOrThrow(id));
    }

    public List<TaskResponse> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public List<TaskResponse> getTasksByAssignee(String username) {
        return taskRepository.findByAssigneeUsername(username).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse updateStatus(Long taskId, TaskStatus newStatus) {
        Task task = findTaskOrThrow(taskId);
        TaskStatus oldStatus = task.getStatus();

        task.changeStatus(newStatus); // leve InvalidStateTransitionException si invalide
        Task saved = taskRepository.save(task);

        eventPublisher.publishEvent(
                new DomainEvent.TaskStatusChangedEvent(taskId, oldStatus, newStatus, Instant.now()));

        return taskMapper.toResponse(saved);
    }

    @Transactional
    public TaskResponse assignTask(Long taskId, String username) {
        Task task = findTaskOrThrow(taskId);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", username));

        task.setAssignee(user);
        Task saved = taskRepository.save(task);

        eventPublisher.publishEvent(new DomainEvent.TaskAssignedEvent(taskId, username, Instant.now()));

        return taskMapper.toResponse(saved);
    }

    @Transactional
    public void deleteTask(Long id) {
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
        log.info("Tache #{} supprimee", id);
    }

    @Transactional
    public CommentResponse addComment(Long taskId, CreateCommentRequest request, String authorUsername) {
        Task task = findTaskOrThrow(taskId);
        User author = userRepository.findByUsername(authorUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", authorUsername));

        Comment comment = Comment.builder()
                .content(request.content())
                .task(task)
                .author(author)
                .build();

        Comment saved = commentRepository.save(comment);
        return toCommentResponse(saved);
    }

    public List<CommentResponse> getComments(Long taskId) {
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(this::toCommentResponse)
                .toList();
    }

    private CommentResponse toCommentResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getAuthor().getUsername(),
                comment.getCreatedAt()
        );
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tache", id));
    }
}
