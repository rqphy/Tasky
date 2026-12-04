package com.tasky.member;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, String> {

    boolean existsByUserIdAndProjectId(String userId, String projectId);

    @EntityGraph(attributePaths = "user")
    List<ProjectMember> findByProjectId(String projectId);
}
