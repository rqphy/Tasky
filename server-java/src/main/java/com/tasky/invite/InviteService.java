package com.tasky.invite;

import java.time.Instant;

import com.tasky.invite.dto.ValidateInviteResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InviteService {

    private final ProjectInviteRepository inviteRepository;

    public InviteService(ProjectInviteRepository inviteRepository) {
        this.inviteRepository = inviteRepository;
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
}