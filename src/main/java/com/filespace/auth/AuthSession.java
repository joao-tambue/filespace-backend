package com.filespace.auth;

import com.filespace.user.User;


public record AuthSession(User user, String accessToken, String refreshToken) {
}
