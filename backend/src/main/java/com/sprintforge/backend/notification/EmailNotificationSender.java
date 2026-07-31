package com.sprintforge.backend.notification;

import com.sprintforge.backend.domain.enums.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Envoi d'email simule (journalise plutot qu'expedie reellement, pour ne pas
 * dependre d'un serveur SMTP externe dans ce projet de demonstration). Le
 * point d'integration reel ({@code JavaMailSender}) est identifie en commentaire
 * comme piste d'evolution.
 */
@Component
@Slf4j
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(String recipient, String subject, String message) {
        // Evolution possible : injecter org.springframework.mail.javamail.JavaMailSender
        // et appeler send(mimeMessage) ici plutot que de journaliser.
        log.info("[EMAIL] a={} | sujet=\"{}\" | message=\"{}\"", recipient, subject, message);
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }
}
