package com.tasky.member;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, String> {

    boolean existsByUserIdAndProjectId(String userId, String projectId);
}
