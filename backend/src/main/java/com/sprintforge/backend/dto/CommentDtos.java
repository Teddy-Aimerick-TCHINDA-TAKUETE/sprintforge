package com.sprintforge.backend.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

/** DTOs lies aux commentaires d'une tache. */
public final class CommentDtos {

    private CommentDtos() {
    }

    public record CreateCommentRequest(
            @NotBlank(message = "Le contenu du commentaire ne peut pas etre vide")
            String content
    ) {
    }

    public record CommentResponse(
            Long id,
            String content,
            String authorUsername,
            Instant createdAt
    ) {
    }
}
