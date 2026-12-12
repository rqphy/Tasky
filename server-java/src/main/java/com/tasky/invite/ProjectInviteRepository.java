package com.tasky.invite;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectInviteRepository extends JpaRepository<ProjectInvite, String> {

    Optional<ProjectInvite> findByProjectIdAndEmail(String projectId, String email);

    @EntityGraph(attributePaths = "invitedBy")
    List<ProjectInvite> findByProjectIdAndStatusOrderByCreatedAtDesc(String projectId, InviteStatus status);

    Optional<ProjectInvite> findByToken(String token);
}
