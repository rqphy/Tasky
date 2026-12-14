package com.tasky.share;

import com.tasky.share.dto.ShareResponse;
import com.tasky.share.exception.ShareLinkNotFound;

import com.tasky.project.ProjectRepository;
import com.tasky.project.exception.ProjectNotFoundException;
import com.tasky.project.Project;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShareService {
    private final ProjectShareTokenRepository shareRepository;
    private final ProjectRepository projectRepository;

    public ShareService(ProjectShareTokenRepository shareRepository, ProjectRepository projectRepository) {
        this.shareRepository = shareRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public ShareResponse getShare(String token) {
        ProjectShareToken shareToken = shareRepository.findByToken(token)
                .orElseThrow(() -> new ShareLinkNotFound());

        if (shareToken.isActive() == false) {
            throw new ShareLinkNotFound();
        }

        Project project = projectRepository.findById(shareToken.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException());

        return ShareResponse.from(project);
    }
}
