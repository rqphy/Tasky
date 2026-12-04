package com.tasky.member.dto;

import com.tasky.project.Project;

public record TransferOwnershipResponse(
    String id,
    String name,
    String emoji,
    String ownerId
) {

    public static TransferOwnershipResponse from(Project project) {
        return new TransferOwnershipResponse(
            project.getId(),
            project.getName(),
            project.getEmoji(),
            project.getOwnerId()
        );
    }
}
