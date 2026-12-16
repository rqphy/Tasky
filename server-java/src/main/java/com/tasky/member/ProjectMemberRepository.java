package com.tasky.member;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, String> {

    boolean existsByUserIdAndProjectId(String userId, String projectId);

    Optional<ProjectMember> findByUserIdAndProjectId(String userId, String projectId);

    void deleteByUserIdAndProjectId(String userId, String projectId);

    void deleteByUserId(String userId);

    long countByProjectId(String projectId);

    @EntityGraph(attributePaths = "user")
    List<ProjectMember> findByProjectId(String projectId);
}
