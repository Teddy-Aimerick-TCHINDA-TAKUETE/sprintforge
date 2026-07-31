package com.sprintforge.backend.notification;

import com.sprintforge.backend.domain.enums.NotificationChannel;

/**
 * Strategie d'envoi de notification. Chaque implementation encapsule un canal
 * de diffusion different ; {@link NotificationService} les selectionne dynamiquement
 * sans jamais dependre d'une implementation concrete - c'est la definition meme
 * du pattern de conception Strategy.
 */
public interface NotificationSender {

    void send(String recipient, String subject, String message);

    NotificationChannel getChannel();
}
