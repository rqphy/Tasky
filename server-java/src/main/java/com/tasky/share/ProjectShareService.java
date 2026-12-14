package com.tasky.share;

import java.security.SecureRandom;
import java.util.HexFormat;

import com.tasky.project.ProjectAccess;
import com.tasky.share.dto.ShareStatusResponse;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectShareService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final ProjectShareTokenRepository shareTokenRepository;
    private final ProjectAccess projectAccess;
    private final Environment environment;

    public ProjectShareService(
        ProjectShareTokenRepository shareTokenRepository,
        ProjectAccess projectAccess,
        Environment environment
    ) {
        this.shareTokenRepository = shareTokenRepository;
        this.projectAccess = projectAccess;
        this.environment = environment;
    }

    @Transactional(readOnly = true)
    public ShareStatusResponse getShareStatus(String projectId) {
        projectAccess.requireMember(projectId);
        return shareTokenRepository.findByProjectId(projectId)
            .filter(ProjectShareToken::isActive)
            .map(token -> ShareStatusResponse.active(shareUrl(token.getToken())))
            .orElseGet(ShareStatusResponse::inactive);
    }

    @Transactional
    public ShareStatusResponse updateShareStatus(String projectId, boolean isActive) {
        projectAccess.requireOwner(projectId);

        if (!isActive) {
            shareTokenRepository.findByProjectId(projectId).ifPresent(token -> {
                token.setActive(false);
                shareTokenRepository.save(token);
            });
            return ShareStatusResponse.inactive();
        }

        ProjectShareToken token = shareTokenRepository.findByProjectId(projectId)
            .map(existing -> {
                existing.setActive(true);
                return existing;
            })
            .orElseGet(() -> {
                ProjectShareToken created = new ProjectShareToken(newToken(), projectId);
                created.setActive(true);
                return created;
            });

        ProjectShareToken saved = shareTokenRepository.save(token);
        return ShareStatusResponse.active(shareUrl(saved.getToken()));
    }

    private String shareUrl(String token) {
        String clientUrl = environment.getProperty("CLIENT_URL", "http://localhost:5173");
        return clientUrl + "/share/" + token;
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
