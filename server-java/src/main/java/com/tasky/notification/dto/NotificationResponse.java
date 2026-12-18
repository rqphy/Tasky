package com.tasky.notification.dto;

import com.tasky.notification.Notification;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

import tools.jackson.databind.ObjectMapper;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationResponse(
    String id,
    String projectId,
    String type,
    String title,
    String message,
    Instant timestamp,
    boolean isRead,
    String actorId,
    Metadata metadata
) {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
            notification.getId(),
            notification.getProjectId(),
            notification.getType()
                .name()
                .toLowerCase(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getCreatedAt(),
            notification.isRead(),
            notification.getActorId(),
            parseMetadata(notification.getMetadata())
        );
    }

    private static Metadata parseMetadata(String metadata) {
        if (metadata == null || metadata.isBlank()) {
            return null;
        }

        StoredMetadata stored = MAPPER.readValue(metadata, StoredMetadata.class);
        return new Metadata(stored.taskId(), stored.taskTitle(), stored.oldColumnName(), stored.newColumnName());
    }

    private record StoredMetadata(
        String taskId,
        String taskTitle,
        String oldColumnName,
        String newColumnName
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Metadata(
        String taskId,
        String taskTitle,
        String oldStatus,
        String newStatus
    ) {}
}
