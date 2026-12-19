package com.tasky.member;

import java.util.List;

import com.tasky.project.dto.ProjectMemberResponse;
import com.tasky.member.dto.TransferOwnershipRequest;
import com.tasky.member.dto.TransferOwnershipResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects/{projectId}")
public class ProjectMemberController {
    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @GetMapping("/members")
    public ResponseEntity<List<ProjectMemberResponse>> getProjectMembers(
        @PathVariable("projectId") String projectId
    ) {
        return ResponseEntity.ok(
            projectMemberService.getProjectMembers(projectId)
        );
    }

    @DeleteMapping("/members/{userId}")
    public ResponseEntity<Void> deleteProjectMember(
        @PathVariable("projectId") String projectId,
        @PathVariable("userId") String userId
    ) {
        projectMemberService.deleteProjectMember(projectId, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transfer-ownership")
    public ResponseEntity<TransferOwnershipResponse> transferOwnership(
        @PathVariable("projectId") String projectId,
        @Valid @RequestBody TransferOwnershipRequest request
    ) {
        return ResponseEntity.ok(
            projectMemberService.transferOwnership(projectId, request)
        );
    }
}
