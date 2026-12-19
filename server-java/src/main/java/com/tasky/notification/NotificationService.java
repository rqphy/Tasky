package com.tasky.notification;

import com.tasky.notification.dto.NotificationResponse;
import com.tasky.notification.dto.MarkAllReadResponse;
import com.tasky.notification.exception.NotificationNotFoundException;
import com.tasky.security.CurrentUser;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUser currentUser;

    public NotificationService(NotificationRepository notificationRepository, CurrentUser currentUser) {
        this.notificationRepository = notificationRepository;
        this.currentUser = currentUser;
    }

    public List<NotificationResponse> getNotifications(String projectId) {
        String userId = currentUser.get()
            .getId();

        List<Notification> notifications = null;

        if (projectId == null || projectId.isBlank()) {
            notifications = notificationRepository.findByUserId(userId);
        } else {
            notifications = notificationRepository.findByProjectIdAndUserId(projectId, userId);
        }

        Instant thirtyDaysAgo = Instant.now()
            .minus(30, ChronoUnit.DAYS);

        // order notifications by createdAt descending
        notifications.sort(
                Comparator.comparing(Notification::getCreatedAt)
                    .reversed()
        );

        // only get notifications newer than 30 days
        notifications.removeIf(
                notification -> notification.getCreatedAt()
                    .isBefore(thirtyDaysAgo)
        );

        return notifications.stream()
            .map(NotificationResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public MarkAllReadResponse readAllNotifications(String projectId) {
        String userId = currentUser.get()
            .getId();
        List<Notification> notifications = null;

        if (projectId == null || projectId.isBlank()) {

            notifications = notificationRepository.findByUserId(userId);
            notifications.forEach(notification -> notification.setRead(true));
            notificationRepository.saveAll(notifications);
        } else {
            notifications = notificationRepository.findByProjectIdAndUserId(projectId, userId);
            notifications.forEach(notification -> notification.setRead(true));
            notificationRepository.saveAll(notifications);
        }

        return new MarkAllReadResponse(true);
    }

    @Transactional
    public NotificationResponse readNotificaiton(String notificationId) {
        String userId = currentUser.get()
            .getId();

        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
            .orElseThrow(NotificationNotFoundException::new);

        notification.setRead(true);
        notificationRepository.save(notification);
        return NotificationResponse.from(notification);
    }
}
