package com.tasky.user.dto;

import com.tasky.user.User;

public record UserAccountResponse(UserResponse user) {

    public static UserAccountResponse from(User user) {
        return new UserAccountResponse(UserResponse.from(user));
    }
}
