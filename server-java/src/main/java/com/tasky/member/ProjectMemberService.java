package com.tasky.member;

import java.util.List;

import com.tasky.project.dto.ProjectMemberResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectMemberService {
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectMemberService(ProjectMemberRepository projectMemberRepository) {
        this.projectMemberRepository = projectMemberRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getProjectMembers(String projectId) {
        return projectMemberRepository.findByProjectId(projectId).stream()
            .map(member -> ProjectMemberResponse.from(member, member.getUser()))
            .toList();
    }
}
