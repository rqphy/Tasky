package com.tasky.user;

import com.tasky.security.CurrentUser;
import com.tasky.user.dto.UserAccountResponse;
import com.tasky.user.dto.UserProfileUpdateRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CurrentUser currentUser;

    public UserService(UserRepository userRepository, CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.currentUser = currentUser;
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

    private static String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
