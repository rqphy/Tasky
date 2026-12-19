package com.tasky.user;

import java.security.SecureRandom;
import java.util.HexFormat;

import com.tasky.security.CurrentUser;
import com.tasky.user.dto.DeleteAccountRequest;
import com.tasky.user.dto.OwnedProjectsErrorResponse.OwnedProject;
import com.tasky.user.dto.UserAccountResponse;
import com.tasky.user.dto.UserProfileUpdateRequest;
import com.tasky.user.dto.UpdateEmailRequest;
import com.tasky.user.dto.UpdatePasswordRequest;
import com.tasky.user.dto.UpdatePasswordResponse;

import com.tasky.auth.PasswordResetTokenRepository;
import com.tasky.auth.RefreshTokenRepository;

import com.tasky.member.ProjectMemberRepository;
import com.tasky.project.ProjectRepository;
import com.tasky.task.TaskRepository;

import com.tasky.user.exception.InvalidPasswordException;
import com.tasky.user.exception.UserStillOwnerOfProjectException;

import com.tasky.auth.exception.EmailAlreadyRegisteredException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String DELETED_USER_NAME = "Deleted User";

    private final UserRepository userRepository;
    private final CurrentUser currentUser;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokens;
    private final RefreshTokenRepository refreshTokens;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMembers;
    private final TaskRepository tasks;

    public UserService(
        UserRepository userRepository,
        CurrentUser currentUser,
        PasswordEncoder passwordEncoder,
        PasswordResetTokenRepository passwordResetTokens,
        RefreshTokenRepository refreshTokens,
        ProjectRepository projectRepository,
        ProjectMemberRepository projectMembers,
        TaskRepository tasks
    ) {
        this.userRepository = userRepository;
        this.currentUser = currentUser;
        this.passwordEncoder = passwordEncoder;
        this.passwordResetTokens = passwordResetTokens;
        this.refreshTokens = refreshTokens;
        this.projectRepository = projectRepository;
        this.projectMembers = projectMembers;
        this.tasks = tasks;
    }

    @Transactional
    public UserAccountResponse updateUserProfile(UserProfileUpdateRequest request) {
        User user = currentUser.get();
        user.setName(request.name());
        user.setBio(normalizeOptional(request.bio()));
        user.setJobTitle(normalizeOptional(request.jobTitle()));
        user.setCompany(normalizeOptional(request.company()));
        return UserAccountResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserAccountResponse updateUserEmail(UpdateEmailRequest request) {
        User user = currentUser.get();

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidPasswordException();
        }

        if (user.getEmail().equals(request.email())) {
            return UserAccountResponse.from(user);
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyRegisteredException();
        }

        user.setEmail(request.email());

        return UserAccountResponse.from(userRepository.save(user));
    }

    @Transactional
    public UpdatePasswordResponse updateUserPassword(UpdatePasswordRequest request) {
        User user = currentUser.get();

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidPasswordException();
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));

        passwordResetTokens.deleteByUserId(user.getId());
        refreshTokens.deleteByUserId(user.getId());

        return new UpdatePasswordResponse("Password updated successfully");
    }

    @Transactional
    public void deleteUser(DeleteAccountRequest request) {
        User user = currentUser.get();

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidPasswordException();
        }

        var ownedProjects = projectRepository.findByOwnerId(user.getId()).stream()
                .map(project -> new OwnedProject(project.getId(), project.getName())).toList();
        if (!ownedProjects.isEmpty()) {
            throw new UserStillOwnerOfProjectException(ownedProjects);
        }

        tasks.findByAssigneeId(user.getId()).forEach(task -> task.setAssigneeId(null));
        projectMembers.deleteByUserId(user.getId());
        refreshTokens.deleteByUserId(user.getId());
        passwordResetTokens.deleteByUserId(user.getId());

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        user.setName(DELETED_USER_NAME);
        user.setEmail("deleted-" + user.getId() + "@deleted.tasky");
        user.setPassword(passwordEncoder.encode(HexFormat.of().formatHex(bytes)));
        userRepository.save(user);
    }

    @Transactional
    public UserAccountResponse deleteUserImage() {
        User user = currentUser.get();
        user.setImageUrl(null);
        return UserAccountResponse.from(userRepository.save(user));
    }

    private static String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
