package com.tasky.share.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateShareStatusRequest(
    @NotNull(message = "isActive is required")
    Boolean isActive
) {
}
