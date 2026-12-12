package com.tasky.invite;

import com.tasky.invite.dto.ValidateInviteResponse;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/invites")
public class InviteController {

    private final InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @GetMapping("/validate")
    public ResponseEntity<ValidateInviteResponse> validateInvite(
        @RequestParam(name = "token", required = false) String token
    ) {
        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(ValidateInviteResponse.tokenRequired());
        }
        return ResponseEntity.ok(inviteService.validateInvite(token));
    }
}