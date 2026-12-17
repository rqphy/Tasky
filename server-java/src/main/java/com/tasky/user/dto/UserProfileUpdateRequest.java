package com.tasky.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserProfileUpdateRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    String name,

    @Size(max = 500, message = "Bio must be less than 500 characters")
    String bio,

    @Size(max = 100, message = "Job title must be less than 100 characters")
    String jobTitle,

    @Size(max = 100, message = "Company must be less than 100 characters")
    String company
) {}
