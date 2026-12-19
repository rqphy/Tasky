package com.tasky.notification;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByProjectIdAndUserId(String projectId, String userId);

    List<Notification> findByUserId(String userId);

    Optional<Notification> findByIdAndUserId(String notificationId, String userId);
}
