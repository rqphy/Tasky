package com.tasky.share.dto;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import com.tasky.column.Column;
import com.tasky.project.Project;
import com.tasky.project.dto.ColumnResponse;

public record ShareResponse(
    String id,
    String name,
    String emoji,
    String ownerId,
    Instant createdAt,
    Instant updatedAt,
    List<ColumnResponse> columns
) {

    public static ShareResponse from(Project project) {
        List<ColumnResponse> columns = project.getColumns().stream()
            .sorted(Comparator.comparingDouble(Column::getPosition))
            .map(ColumnResponse::from)
            .toList();

        return new ShareResponse(
            project.getId(),
            project.getName(),
            project.getEmoji(),
            project.getOwnerId(),
            project.getCreatedAt(),
            project.getUpdatedAt(),
            columns
        );
    }
}
