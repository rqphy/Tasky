package com.tasky.project;

import com.tasky.member.ProjectRole;
import com.tasky.project.exception.OwnerActionForbiddenException;
import com.tasky.project.exception.ProjectAccessDeniedException;
import com.tasky.project.exception.ProjectNotFoundException;
import com.tasky.security.CurrentUser;
import com.tasky.user.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectAccess {

    private final ProjectRepository projectRepository;
    private final CurrentUser currentUser;

    public ProjectAccess(ProjectRepository projectRepository, CurrentUser currentUser) {
        this.projectRepository = projectRepository;
        this.currentUser = currentUser;
    }

    public User currentUser() {
        return currentUser.get();
    }

    @Transactional(readOnly = true)
    public Project requireMember(String projectId) {
        String userId = currentUser().getId();
        Project project = findProject(projectId);

        boolean isMember = project.getMembers().stream()
                .anyMatch(member -> member.getUserId().equals(userId)
                        && (member.getRole() == ProjectRole.OWNER || member.getRole() == ProjectRole.MEMBER));
        if (!project.getOwnerId().equals(userId) && !isMember) {
            throw new ProjectAccessDeniedException();
        }

        return project;
    }

    @Transactional(readOnly = true)
    public Project requireAccess(String projectId) {
        String userId = currentUser().getId();
        Project project = findProject(projectId);

        boolean isMember = project.getMembers().stream()
                .anyMatch(member -> member.getUserId().equals(userId));
        if (!project.getOwnerId().equals(userId) && !isMember) {
            throw new ProjectAccessDeniedException();
        }

        return project;
    }

    private Project findProject(String projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public Project requireOwner(String projectId) {
        Project project = findProject(projectId);
        if (!project.getOwnerId().equals(currentUser().getId())) {
            throw new OwnerActionForbiddenException();
        }

        return project;
    }
}
