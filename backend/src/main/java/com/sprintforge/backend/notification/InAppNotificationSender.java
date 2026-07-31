package com.sprintforge.backend.notification;

import com.sprintforge.backend.domain.enums.NotificationChannel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Notifications "in-app" conservees en memoire (une table dediee serait la
 * prochaine etape naturelle pour une persistance entre redemarrages). Les
 * collections concurrentes ({@link ConcurrentHashMap}, {@link CopyOnWriteArrayList})
 * rendent cette implementation naturellement thread-safe, utile puisque
 * {@code NotificationService} est appelee de maniere asynchrone.
 */
@Component
public class InAppNotificationSender implements NotificationSender {

    private final Map<String, List<String>> inbox = new ConcurrentHashMap<>();

    @Override
    public void send(String recipient, String subject, String message) {
        inbox.computeIfAbsent(recipient, key -> new CopyOnWriteArrayList<>())
                .add("%s : %s".formatted(subject, message));
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.IN_APP;
    }

    public List<String> getNotificationsFor(String username) {
        return inbox.getOrDefault(username, List.of());
    }
}
