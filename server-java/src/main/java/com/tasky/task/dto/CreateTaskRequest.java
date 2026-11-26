package com.tasky.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(

    @NotBlank(message = "Column ID is required")
    String columnId,

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title too long")
    String title,

    String description,
    String assigneeId,

    @Pattern(regexp = "BUG|FEATURE|IMPROVEMENT|DOCUMENTATION|CHORE", message = "Invalid label")
    String label,

    @Pattern(regexp = "URGENT|HIGH|MEDIUM|LOW|NONE", message = "Invalid priority")
    String priority
) {
}