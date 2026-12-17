package com.tasky.task.dto;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import com.tasky.column.dto.ColumnResponse;
import com.tasky.comment.Comment;
import com.tasky.project.dto.ProjectMemberResponse;
import com.tasky.task.Task;
import com.tasky.user.User;

public record DetailedTaskResponse(
    String id,
    String columnId,
    String title,
    String description,
    String assigneeId,
    String label,
    String priority,
    double position,
    Instant createdAt,
    Instant updatedAt,
    ColumnResponse column,
    ProjectMemberResponse.PublicUser assignee,
    List<CommentResponse> comments
) {

    public static DetailedTaskResponse from(Task task) {
        User assignee = task.getAssignee();
        List<CommentResponse> comments = task.getComments()
            .stream()
            .sorted(Comparator.comparing(Comment::getCreatedAt))
            .map(CommentResponse::from)
            .toList();

        return new DetailedTaskResponse(
            task.getId(),
            task.getColumnId(),
            task.getTitle(),
            task.getDescription(),
            task.getAssigneeId(),
            task.getLabel() == null ? null : task.getLabel().name(),
            task.getPriority().name(),
            task.getPosition(),
            task.getCreatedAt(),
            task.getUpdatedAt(),
            ColumnResponse.from(task.getColumn()),
            assignee == null ? null : ProjectMemberResponse.PublicUser.from(assignee),
            comments
        );
    }

    public record CommentResponse(
        String id,
        String content,
        String taskId,
        String authorId,
        Instant createdAt,
        ProjectMemberResponse.PublicUser author
    ) {

        public static CommentResponse from(Comment comment) {
            User author = comment.getAuthor();
            return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getTaskId(),
                comment.getAuthorId(),
                comment.getCreatedAt(),
                author == null ? null : ProjectMemberResponse.PublicUser.from(author)
            );
        }
    }
}
