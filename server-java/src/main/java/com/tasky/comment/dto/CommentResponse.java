package com.tasky.comment.dto;

import java.time.Instant;

import com.tasky.comment.Comment;
import com.tasky.project.dto.ProjectMemberResponse;
import com.tasky.user.User;

public record CommentResponse(
    String id,
    String content,
    String taskId,
    String authorId,
    Instant createdAt,
    ProjectMemberResponse.PublicUser author
) {

    public static CommentResponse from(Comment comment, User author) {
        return new CommentResponse(
            comment.getId(),
            comment.getContent(),
            comment.getTaskId(),
            comment.getAuthorId(),
            comment.getCreatedAt(),
            ProjectMemberResponse.PublicUser.from(author)
        );
    }
}
