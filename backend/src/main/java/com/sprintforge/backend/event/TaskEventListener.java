package com.sprintforge.backend.event;

import com.sprintforge.backend.domain.enums.NotificationChannel;
import com.sprintforge.backend.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Ecoute unique de tous les {@link DomainEvent}, quel que soit leur sous-type
 * concret. Le {@code switch} par pattern matching ci-dessous est exhaustif SANS
 * clause {@code default} : {@link DomainEvent} etant {@code sealed}, le compilateur
 * connait la liste complete des cas possibles et empecherait la compilation si
 * l'un d'eux n'etait pas traite.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TaskEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void onDomainEvent(DomainEvent event) {
        String description = switch (event) {
            case DomainEvent.TaskCreatedEvent e ->
                    "Nouvelle tache creee : \"%s\" (#%d)".formatted(e.title(), e.taskId());
            case DomainEvent.TaskStatusChangedEvent e ->
                    "Tache #%d : %s -> %s".formatted(e.taskId(), e.oldStatus(), e.newStatus());
            case DomainEvent.TaskAssignedEvent e ->
                    "Tache #%d assignee a %s".formatted(e.taskId(), e.assigneeUsername());
        };

        log.info("[Evenement de domaine] {}", description);

        if (event instanceof DomainEvent.TaskAssignedEvent assigned) {
            notificationService.notify(NotificationChannel.IN_APP, assigned.assigneeUsername(),
                    "Nouvelle tache assignee", description);
        }
    }
}
