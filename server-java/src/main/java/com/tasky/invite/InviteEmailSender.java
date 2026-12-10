package com.tasky.invite;

import java.util.Map;

import com.tasky.member.ProjectRole;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InviteEmailSender {

    private static final Logger log = LoggerFactory.getLogger(InviteEmailSender.class);

    private final Environment environment;
    private final RestClient restClient = RestClient.create();

    public InviteEmailSender(Environment environment) {
        this.environment = environment;
    }

    public boolean send(
        String to,
        String projectName,
        String projectEmoji,
        String inviterName,
        ProjectRole role,
        String token
    ) {
        String apiKey = environment.getProperty("RESEND_API_KEY");
        String from = environment.getProperty("RESEND_FROM_EMAIL");
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("RESEND_API_KEY is not configured; skipping invite email");
            return false;
        }
        if (from == null || from.isBlank()) {
            log.warn("RESEND_FROM_EMAIL is not configured; skipping invite email");
            return false;
        }

        String acceptUrl = inviteUrl(token);
        String subject = "You've been invited to " + projectEmoji + " " + projectName;
        String html = renderHtml(projectName, projectEmoji, inviterName, role, acceptUrl);

        try {
            restClient.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "from", from,
                    "to", to,
                    "subject", subject,
                    "html", html
                ))
                .retrieve()
                .toBodilessEntity();
            return true;
        } catch (RuntimeException exception) {
            log.error("Failed to send invite email: {}", exception.getMessage());
            return false;
        }
    }

    private String inviteUrl(String token) {
        String clientUrl = environment.getProperty("CLIENT_URL", "http://localhost:5173");
        return clientUrl + "/invite/" + token;
    }

    private static String renderHtml(
        String projectName,
        String projectEmoji,
        String inviterName,
        ProjectRole role,
        String acceptUrl
    ) {
        String roleLabel = role == ProjectRole.MEMBER ? "Member" : "Viewer";
        return """
            <!DOCTYPE html>
            <html lang="en">
            <body>
              <p>%s %s</p>
              <p><strong>%s</strong> invited you to join <strong>%s</strong> as a %s.</p>
              <p><a href="%s">Accept invitation</a></p>
              <p>This invitation link expires in 7 days.</p>
            </body>
            </html>
            """.formatted(
                escapeHtml(projectEmoji),
                escapeHtml(projectName),
                escapeHtml(inviterName),
                escapeHtml(projectName),
                roleLabel,
                escapeHtml(acceptUrl)
            );
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}
