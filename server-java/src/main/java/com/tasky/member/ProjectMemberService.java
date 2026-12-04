package com.tasky.member;

import java.util.List;

import com.tasky.member.exception.MemberNotFoundException;
import com.tasky.member.exception.OwnerCannotLeaveException;
import com.tasky.project.Project;
import com.tasky.project.ProjectAccess;
import com.tasky.project.ProjectRepository;
import com.tasky.project.dto.ProjectMemberResponse;
import com.tasky.project.exception.ProjectAccessDeniedException;
import com.tasky.project.exception.ProjectNotFoundException;
import com.tasky.task.TaskRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectMemberService {
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ProjectAccess projectAccess;

    public ProjectMemberService(
        ProjectMemberRepository projectMemberRepository,
        ProjectRepository projectRepository,
        TaskRepository taskRepository,
        ProjectAccess projectAccess
    ) {
        this.projectMemberRepository = projectMemberRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.projectAccess = projectAccess;
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getProjectMembers(String projectId) {
        return projectMemberRepository.findByProjectId(projectId).stream()
            .map(member -> ProjectMemberResponse.from(member, member.getUser()))
            .toList();
    }

    @Transactional
    public void deleteProjectMember(String projectId, String userId) {
        String requesterId = projectAccess.currentUser().getId();
        Project project = projectRepository.findById(projectId)
            .orElseThrow(ProjectNotFoundException::new);
        projectMemberRepository.findByUserIdAndProjectId(userId, projectId)
            .orElseThrow(MemberNotFoundException::new);

        boolean isSelfLeave = requesterId.equals(userId);
        boolean isRequesterOwner = project.getOwnerId().equals(requesterId);

        if (isSelfLeave) {
            if (isRequesterOwner) {
                throw new OwnerCannotLeaveException();
            }
        } else if (!isRequesterOwner) {
            throw new ProjectAccessDeniedException();
        }

        taskRepository.findByAssigneeIdAndColumnProjectId(userId, projectId)
            .forEach(task -> task.setAssigneeId(null));
        projectMemberRepository.deleteByUserIdAndProjectId(userId, projectId);
    }
}
