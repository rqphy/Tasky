package com.tasky.member;

import java.util.List;

import com.tasky.project.dto.ProjectMemberResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/projects/{projectId}/members")
public class ProjectMemberController {
    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectMemberResponse>> getProjectMembers(
        @PathVariable("projectId") String projectId
    ) {
        return ResponseEntity.ok(projectMemberService.getProjectMembers(projectId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteProjectMember(
        @PathVariable("projectId") String projectId,
        @PathVariable("userId") String userId
    ) {
        projectMemberService.deleteProjectMember(projectId, userId);
        return ResponseEntity.noContent().build();
    }
}
