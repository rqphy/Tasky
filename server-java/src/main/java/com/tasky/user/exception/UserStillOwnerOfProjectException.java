package com.tasky.user.exception;

import java.util.List;

import com.tasky.user.dto.OwnedProjectsErrorResponse.OwnedProject;

public class UserStillOwnerOfProjectException extends RuntimeException {

    private final List<OwnedProject> ownedProjects;

    public UserStillOwnerOfProjectException(List<OwnedProject> ownedProjects) {
        this.ownedProjects = ownedProjects;
    }

    public List<OwnedProject> getOwnedProjects() {
        return ownedProjects;
    }
}
        