package com.tasky.user.dto;

import java.util.List;

public record OwnedProjectsErrorResponse(
    String error,
    List<OwnedProject> ownedProjects
) {

    public record OwnedProject(
        String id,
        String name
    ) {}
}
