package com.tasky.member;

import java.util.List;

import com.tasky.member.exception.CannotTransferToSelfException;
import com.tasky.member.exception.MemberNotFoundException;
import com.tasky.member.exception.NotEnoughMembersException;
import com.tasky.member.exception.OnlyOwnerCanTransferException;
import com.tasky.member.exception.OwnerCannotLeaveException;
import com.tasky.member.dto.TransferOwnershipRequest;
import com.tasky.member.dto.TransferOwnershipResponse;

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

    @Transactional
    public TransferOwnershipResponse transferOwnership(String projectId, TransferOwnershipRequest request) {
        String requesterId = projectAccess.currentUser().getId();
        String newOwnerId = request.userId();
        Project project = projectRepository.findById(projectId)
            .orElseThrow(ProjectNotFoundException::new);

        if (!project.getOwnerId().equals(requesterId)) {
            throw new OnlyOwnerCanTransferException();
        }

        if (newOwnerId.equals(requesterId)) {
            throw new CannotTransferToSelfException();
        }

        if (projectMemberRepository.countByProjectId(projectId) < 2) {
            throw new NotEnoughMembersException();
        }

        ProjectMember newOwner = projectMemberRepository.findByUserIdAndProjectId(newOwnerId, projectId)
            .orElseThrow(MemberNotFoundException::new);
        ProjectMember previousOwner = projectMemberRepository.findByUserIdAndProjectId(requesterId, projectId)
            .orElseThrow(MemberNotFoundException::new);

        project.setOwnerId(newOwnerId);
        newOwner.setRole(ProjectRole.OWNER);
        previousOwner.setRole(ProjectRole.MEMBER);
        return TransferOwnershipResponse.from(project);
    }
}
