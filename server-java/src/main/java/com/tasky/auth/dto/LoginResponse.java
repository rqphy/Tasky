package com.tasky.auth.dto;

import com.tasky.user.dto.UserResponse;

public record LoginResponse(
    UserResponse user,
    String accessToken,
    String refreshToken
) {
}
