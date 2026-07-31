package com.sprintforge.backend.event;

import com.sprintforge.backend.domain.enums.TaskStatus;

import java.time.Instant;

/**
 * Hierarchie scellee des evenements de domaine publies via
 * {@code ApplicationEventPublisher}.
 * <p>
 * {@code sealed} restreint explicitement les implementations possibles aux trois
 * records imbriques ci-dessous (le compilateur refuse toute autre classe qui
 * tenterait d'implementer {@code DomainEvent} ailleurs). Comme les permis sont
 * tous declares dans ce meme fichier, la clause {@code permits} peut etre omise :
 * le compilateur l'infere. Combine a un {@code switch} par pattern matching (voir
 * {@code TaskEventListener}), cela donne une verification d'exhaustivite a la
 * compilation : si un quatrieme evenement est ajoute un jour, chaque {@code switch}
 * qui aura oublie de le gerer cessera immediatement de compiler.
 */
public sealed interface DomainEvent {

    Instant occurredAt();

    record TaskCreatedEvent(Long taskId, String title, Instant occurredAt) implements DomainEvent {
    }

    record TaskStatusChangedEvent(Long taskId, TaskStatus oldStatus, TaskStatus newStatus,
                                   Instant occurredAt) implements DomainEvent {
    }

    record TaskAssignedEvent(Long taskId, String assigneeUsername, Instant occurredAt) implements DomainEvent {
    }
}
