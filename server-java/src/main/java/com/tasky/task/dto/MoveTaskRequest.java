package com.tasky.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MoveTaskRequest(

    @NotBlank(message = "Column ID is required")
    String columnId,

    @NotNull(message = "Position is required")
    Double position
) {
}
