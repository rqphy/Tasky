package com.tasky.invite.dto;

import java.time.Instant;

import com.tasky.invite.ProjectInvite;
import com.tasky.project.dto.ProjectMemberResponse;
import com.tasky.user.User;

public record InviteResponse(
    String id,
    String projectId,
    String email,
    String role,
    String status,
    Instant expiresAt,
    Instant createdAt,
    ProjectMemberResponse.PublicUser invitedBy
) {
    public static InviteResponse from(ProjectInvite invite, User invitedBy) {
        return new InviteResponse(
            invite.getId(),
            invite.getProjectId(),
            invite.getEmail(),
            invite.getRole().name(),
            invite.getStatus().name(),
            invite.getExpiresAt(),
            invite.getCreatedAt(),
            invitedBy == null ? null : ProjectMemberResponse.PublicUser.from(invitedBy)
        );
    }
}
