package com.tasky.user;

import com.tasky.user.dto.UserAccountResponse;
import com.tasky.user.dto.UserProfileUpdateRequest;
import com.tasky.user.dto.UpdateEmailRequest;
import com.tasky.user.dto.UpdatePasswordRequest;
import com.tasky.user.dto.UpdatePasswordResponse;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController()
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/me/profile")
    public UserAccountResponse updateUserProfile(@RequestBody @Valid UserProfileUpdateRequest request) {
        return userService.updateUserProfile(request);
    }

    @PatchMapping("/me/email")
    public UserAccountResponse updateUserEmail(@RequestBody @Valid UpdateEmailRequest request) {
        return userService.updateUserEmail(request);
    }

    @PatchMapping("/me/password")
    public UpdatePasswordResponse updateUserPassword(@RequestBody @Valid UpdatePasswordRequest request) {
        return userService.updateUserPassword(request);
    }
}
