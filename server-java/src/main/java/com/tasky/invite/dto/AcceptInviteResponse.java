package com.tasky.invite.dto;

import com.tasky.member.ProjectMember;
import com.tasky.project.Project;
import com.tasky.project.dto.ProjectMemberResponse;
import com.tasky.user.User;

public record AcceptInviteResponse(
    ProjectMemberResponse member,
    ProjectSummary project
) {
    public static AcceptInviteResponse from(ProjectMember member, User user, Project project) {
        return new AcceptInviteResponse(
            ProjectMemberResponse.from(member, user),
            new ProjectSummary(project.getId(), project.getName(), project.getEmoji())
        );
    }

    public record ProjectSummary(String id, String name, String emoji) {
    }
}
