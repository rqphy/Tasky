package com.tasky.invite.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tasky.member.ProjectRole;
import com.tasky.project.Project;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidateInviteResponse(
        boolean valid,
        ProjectSummary project,
        String email,
        String role,
        Instant expiresAt,
        String reason) {
    public static ValidateInviteResponse valid(
            Project project,
            String email,
            ProjectRole role,
            Instant expiresAt) {
        return new ValidateInviteResponse(
                true,
                new ProjectSummary(project.getId(), project.getName(), project.getEmoji()),
                email,
                role.name(),
                expiresAt,
                null);
    }

    public static ValidateInviteResponse invalid() {
        return new ValidateInviteResponse(false, null, null, null, null, "Invalid or expired invite");
    }

    public static ValidateInviteResponse tokenRequired() {
        return new ValidateInviteResponse(false, null, null, null, null, "Token is required");
    }

    public record ProjectSummary(String id, String name, String emoji) {
    }
}
