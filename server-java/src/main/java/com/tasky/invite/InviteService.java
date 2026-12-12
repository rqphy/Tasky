package com.tasky.invite;

import com.tasky.project.ProjectAccess;
import com.tasky.user.User;
import com.tasky.member.ProjectMemberRepository;
import com.tasky.member.ProjectMember;

import com.tasky.invite.dto.ValidateInviteResponse;
import com.tasky.invite.dto.AcceptInviteResponse;
import com.tasky.invite.exception.InvalidInviteException;
import com.tasky.invite.exception.InviteEmailMismatchException;
import com.tasky.invite.exception.UserAlreadyMemberException;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InviteService {

    private final ProjectInviteRepository inviteRepository;
    private final ProjectAccess projectAccess;
    private final ProjectMemberRepository projectMemberRepository;

    public InviteService(ProjectInviteRepository inviteRepository, ProjectAccess projectAccess,
            ProjectMemberRepository projectMemberRepository) {
        this.inviteRepository = inviteRepository;
        this.projectAccess = projectAccess;
        this.projectMemberRepository = projectMemberRepository;
    }

    @Transactional(readOnly = true)
    public ValidateInviteResponse validateInvite(String token) {
        ProjectInvite invite = inviteRepository.findByToken(token).orElse(null);

        if (invite == null || invite.getExpiresAt().isBefore(Instant.now())
                || invite.getStatus() != InviteStatus.PENDING) {
            return ValidateInviteResponse.invalid();
        }
        return ValidateInviteResponse.valid(invite.getProject(), invite.getEmail(), invite.getRole(),
                invite.getExpiresAt());
    }

    @Transactional
    public AcceptInviteResponse acceptInvite(String token) {
        ProjectInvite invite = inviteRepository.findByToken(token)
                .orElseThrow(InvalidInviteException::new);
        if (invite.getExpiresAt().isBefore(Instant.now()) || invite.getStatus() != InviteStatus.PENDING) {
            throw new InvalidInviteException();
        }

        User user = projectAccess.currentUser();
        if (!invite.getEmail().equalsIgnoreCase(user.getEmail())) {
            throw new InviteEmailMismatchException();
        }

        boolean isProjectMember = projectMemberRepository.existsByUserIdAndProjectId(user.getId(), invite.getProjectId());
        boolean isOwner = invite.getProject().getOwnerId().equals(user.getId());
        if (isProjectMember || isOwner) {
            throw new UserAlreadyMemberException();
        }

        ProjectMember projectMember = new ProjectMember(user.getId(), invite.getProjectId(), invite.getRole());
        projectMemberRepository.save(projectMember);

        invite.setStatus(InviteStatus.ACCEPTED);
        invite.setAcceptedAt(Instant.now());
        inviteRepository.save(invite);

        return AcceptInviteResponse.from(projectMember, user, invite.getProject());
    }
}