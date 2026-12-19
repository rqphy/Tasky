package com.tasky.member.dto;

import jakarta.validation.constraints.NotBlank;

public record TransferOwnershipRequest(
    @NotBlank(message = "User ID is required")
    String userId
) {
}
