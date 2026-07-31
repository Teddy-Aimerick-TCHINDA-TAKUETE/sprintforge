package com.sprintforge.backend.domain.enums;

/**
 * Canal de diffusion d'une notification. Sert de cle au pattern Strategy
 * mis en oeuvre par {@code NotificationService} / {@code NotificationSender}.
 */
public enum NotificationChannel {
    EMAIL,
    IN_APP
}
