package com.sprintforge.backend.notification;

import com.sprintforge.backend.domain.enums.NotificationChannel;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Point d'entree unique pour l'envoi de notifications, quel que soit le canal.
 * <p>
 * Spring injecte automatiquement la {@link List} de tous les beans qui implementent
 * {@link NotificationSender} : ajouter un futur canal SMS se resume a creer une
 * nouvelle classe {@code @Component implements NotificationSender}, sans toucher
 * une seule ligne de cette classe (principe ouvert/ferme). La liste est reduite en
 * {@link Map} via un collecteur de Stream a la construction.
 */
@Service
public class NotificationService {

    private final Map<NotificationChannel, NotificationSender> senders;

    public NotificationService(List<NotificationSender> notificationSenders) {
        this.senders = notificationSenders.stream()
                .collect(Collectors.toMap(NotificationSender::getChannel, Function.identity()));
    }

    @Async
    public void notify(NotificationChannel channel, String recipient, String subject, String message) {
        NotificationSender sender = senders.get(channel);
        if (sender == null) {
            throw new IllegalArgumentException("Canal de notification non supporte : " + channel);
        }
        sender.send(recipient, subject, message);
    }
}
