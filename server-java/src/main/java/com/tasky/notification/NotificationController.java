package com.tasky.notification;

import com.tasky.notification.dto.NotificationResponse;
import com.tasky.notification.dto.MarkAllReadResponse;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
        @RequestParam(name = "projectId", required = false) String projectId
    ) {
        return ResponseEntity.ok(notificationService.getNotifications(projectId));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<MarkAllReadResponse> readAllNotifications(
        @RequestParam(name = "projectId", required = false) String projectId
    ) {
        return ResponseEntity.ok(notificationService.readAllNotifications(projectId));
    }

    @PatchMapping("{notificationId}/read")
    public ResponseEntity<NotificationResponse> markRead(@PathVariable(name = "notificationId") String notificationId) {
        return ResponseEntity.ok(notificationService.readNotificaiton(notificationId));
    }
}
