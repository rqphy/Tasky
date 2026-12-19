package com.tasky.invite.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateInviteRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    String email,

    @Pattern(regexp = "VIEWER|MEMBER", message = "Invalid role")
    String role
) {
}
