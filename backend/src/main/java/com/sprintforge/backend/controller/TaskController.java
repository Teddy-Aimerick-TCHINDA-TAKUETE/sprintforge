package com.sprintforge.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sprintforge.backend.dto.ApiResponse;
import com.sprintforge.backend.dto.CommentDtos.CommentResponse;
import com.sprintforge.backend.dto.CommentDtos.CreateCommentRequest;
import com.sprintforge.backend.dto.TaskDtos.CreateTaskRequest;
import com.sprintforge.backend.dto.TaskDtos.TaskResponse;
import com.sprintforge.backend.dto.TaskDtos.UpdateTaskStatusRequest;
import com.sprintforge.backend.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Taches", description = "Gestion des taches (bugs, fonctionnalites, user stories) et de leurs commentaires")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Creer une tache (BUG, FEATURE ou USER_STORY)")
    public ResponseEntity<ApiResponse<TaskResponse>> create(@Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recuperer une tache par identifiant")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.getTaskById(id)));
    }

    @GetMapping
    @Operation(summary = "Lister les taches d'un projet")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByProject(@RequestParam Long projectId) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.getTasksByProject(projectId)));
    }

    @GetMapping("/mine")
    @Operation(summary = "Lister mes taches assignees, tous projets confondus")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getMine(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.getTasksByAssignee(authentication.getName())));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Changer le statut d'une tache (machine a etats validee cote serveur)")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(@PathVariable Long id,
                                                                   @Valid @RequestBody UpdateTaskStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.updateStatus(id, request.newStatus())));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assigner une tache a un utilisateur")
    public ResponseEntity<ApiResponse<TaskResponse>> assign(@PathVariable Long id, @RequestParam String username) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.assignTask(id, username)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Supprimer une tache (ADMIN ou MANAGER uniquement)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "Ajouter un commentaire a une tache")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(@PathVariable Long id,
                                                                    @Valid @RequestBody CreateCommentRequest request,
                                                                    Authentication authentication) {
        CommentResponse response = taskService.addComment(id, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Lister les commentaires d'une tache")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.getComments(id)));
    }
}
