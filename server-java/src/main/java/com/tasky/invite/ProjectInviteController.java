package com.tasky.invite;

import java.util.List;

import com.tasky.invite.dto.CreateInviteRequest;
import com.tasky.invite.dto.CreateInviteResponse;
import com.tasky.invite.dto.InviteResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects/{projectId}/invites")
public class ProjectInviteController {
    private final ProjectInviteService inviteService;

    public ProjectInviteController(ProjectInviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping
    public ResponseEntity<CreateInviteResponse> createInvite(
        @PathVariable("projectId") String projectId,
        @Valid @RequestBody CreateInviteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inviteService.createInvite(projectId, request));
    }

    @GetMapping
    public List<InviteResponse> listInvites(@PathVariable("projectId") String projectId) {
        return inviteService.listInvites(projectId);
    }

    @DeleteMapping("/{inviteId}")
    public ResponseEntity<Void> revokeInvite(
        @PathVariable("projectId") String projectId,
        @PathVariable("inviteId") String inviteId
    ) {
        inviteService.revokeInvite(projectId, inviteId);
        return ResponseEntity.noContent().build();
    }
}
