package com.tasky.share;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;

import com.tasky.share.dto.ShareStatusResponse;
import com.tasky.share.dto.UpdateShareStatusRequest;

@RestController
@RequestMapping("/projects/{projectId}/share")
public class ProjectShareController {

    private final ProjectShareService shareService;

    public ProjectShareController(ProjectShareService shareService) {
        this.shareService = shareService;
    }

    @GetMapping()
    public ResponseEntity<ShareStatusResponse> getShareStatus(@PathVariable String projectId) {
        return ResponseEntity.ok(shareService.getShareStatus(projectId));
    }

    @PatchMapping()
    public ResponseEntity<ShareStatusResponse> updateShareStatus(
        @PathVariable String projectId,
        @RequestBody @Valid UpdateShareStatusRequest request
    ) {
        return ResponseEntity.ok(shareService.updateShareStatus(projectId, request.isActive()));
    }
}
