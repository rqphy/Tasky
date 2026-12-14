package com.tasky.share;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectShareTokenRepository extends JpaRepository<ProjectShareToken, String> {
    Optional<ProjectShareToken> findByToken(String token);

    Optional<ProjectShareToken> findByProjectId(String projectId);
}
