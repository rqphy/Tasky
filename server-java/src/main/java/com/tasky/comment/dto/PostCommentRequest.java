package com.tasky.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostCommentRequest(
    @NotBlank(message = "Content is required")
    @Size(max = 5000, message = "Comment too long")
    String content
) {
}