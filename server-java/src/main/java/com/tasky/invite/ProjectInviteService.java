package com.tasky.invite;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;

import com.tasky.invite.dto.CreateInviteRequest;
import com.tasky.invite.dto.CreateInviteResponse;
import com.tasky.invite.dto.InviteResponse;
import com.tasky.invite.exception.AlreadyProjectMemberException;
import com.tasky.invite.exception.InviteNotFoundException;
import com.tasky.member.ProjectMemberRepository;
import com.tasky.member.ProjectRole;
import com.tasky.project.Project;
import com.tasky.project.ProjectAccess;
import com.tasky.user.User;
import com.tasky.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectInviteService {

    private static final Duration INVITE_EXPIRY = Duration.ofDays(7);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ProjectInviteRepository inviteRepository;
    private final ProjectMemberRepository members;
    private final UserRepository users;
    private final ProjectAccess projectAccess;
    private final InviteEmailSender inviteEmailSender;

    public ProjectInviteService(
        ProjectInviteRepository inviteRepository,
        ProjectMemberRepository members,
        UserRepository users,
        ProjectAccess projectAccess,
        InviteEmailSender inviteEmailSender
    ) {
        this.inviteRepository = inviteRepository;
        this.members = members;
        this.users = users;
        this.projectAccess = projectAccess;
        this.inviteEmailSender = inviteEmailSender;
    }

    @Transactional
    public CreateInviteResponse createInvite(String projectId, CreateInviteRequest request) {
        User inviter = projectAccess.currentUser();
        Project project = projectAccess.requireOwner(projectId);
        String email = request.email().toLowerCase().trim();
        ProjectRole role = request.role() == null ? ProjectRole.MEMBER : ProjectRole.valueOf(request.role());

        users.findByEmail(email).ifPresent(existing -> {
            boolean isOwner = project.getOwnerId().equals(existing.getId());
            boolean isMember = members.existsByUserIdAndProjectId(existing.getId(), projectId);
            if (isOwner || isMember) {
                throw new AlreadyProjectMemberException();
            }
        });

        String token = newToken();
        Instant expiresAt = Instant.now().plus(INVITE_EXPIRY);
        ProjectInvite invite = inviteRepository.findByProjectIdAndEmail(projectId, email)
            .map(existing -> refresh(existing, role, token, inviter.getId(), expiresAt))
            .orElseGet(() -> new ProjectInvite(projectId, email, role, token, inviter.getId(), expiresAt));

        ProjectInvite saved = inviteRepository.save(invite);
        boolean emailSent = inviteEmailSender.send(
            email,
            project.getName(),
            project.getEmoji(),
            inviter.getName() == null ? "Someone" : inviter.getName(),
            role,
            token
        );
        return CreateInviteResponse.from(saved, emailSent);
    }

    @Transactional(readOnly = true)
    public List<InviteResponse> listInvites(String projectId) {
        projectAccess.requireOwner(projectId);
        return inviteRepository.findByProjectIdAndStatusOrderByCreatedAtDesc(projectId, InviteStatus.PENDING)
            .stream()
            .map(invite -> InviteResponse.from(invite, invite.getInvitedBy()))
            .toList();
    }

    @Transactional
    public void revokeInvite(String projectId, String inviteId) {
        projectAccess.requireOwner(projectId);
        ProjectInvite invite = inviteRepository.findById(inviteId)
            .filter(found -> found.getProjectId().equals(projectId))
            .orElseThrow(InviteNotFoundException::new);
        invite.setStatus(InviteStatus.REVOKED);
        inviteRepository.save(invite);
    }

    private static ProjectInvite refresh(
        ProjectInvite invite,
        ProjectRole role,
        String token,
        String invitedById,
        Instant expiresAt
    ) {
        invite.setRole(role);
        invite.setToken(token);
        invite.setInvitedById(invitedById);
        invite.setExpiresAt(expiresAt);
        invite.setStatus(InviteStatus.PENDING);
        invite.setAcceptedAt(null);
        return invite;
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
