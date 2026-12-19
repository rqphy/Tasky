package com.tasky.invite;

import com.tasky.invite.dto.ValidateInviteResponse;
import com.tasky.invite.dto.AcceptInviteResponse;
import com.tasky.invite.dto.AcceptInviteRequest;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/invites")
public class InviteController {

    private final InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @GetMapping("/validate")
    public ResponseEntity<ValidateInviteResponse> validateInvite(
            @RequestParam(name = "token", required = false) String token) {
        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(ValidateInviteResponse.tokenRequired());
        }
        return ResponseEntity.ok(inviteService.validateInvite(token));
    }

    @PostMapping("/accept")
    public ResponseEntity<AcceptInviteResponse> acceptInvite(
            @RequestBody @Valid AcceptInviteRequest request) {
        return ResponseEntity.ok(inviteService.acceptInvite(request.token()));
    }
}