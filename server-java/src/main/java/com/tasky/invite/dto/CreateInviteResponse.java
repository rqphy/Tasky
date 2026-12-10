package com.tasky.invite.dto;

import java.time.Instant;

import com.tasky.invite.ProjectInvite;

public record CreateInviteResponse(
    String id,
    String projectId,
    String email,
    String role,
    String token,
    String status,
    String invitedById,
    Instant expiresAt,
    Instant acceptedAt,
    Instant createdAt,
    boolean emailSent
) {
    public static CreateInviteResponse from(ProjectInvite invite, boolean emailSent) {
        return new CreateInviteResponse(
            invite.getId(),
            invite.getProjectId(),
            invite.getEmail(),
            invite.getRole().name(),
            invite.getToken(),
            invite.getStatus().name(),
            invite.getInvitedById(),
            invite.getExpiresAt(),
            invite.getAcceptedAt(),
            invite.getCreatedAt(),
            emailSent
        );
    }
}
