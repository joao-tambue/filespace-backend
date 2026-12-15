package com.filespace.security;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;


@Component
public class AuthCookies {

    public static final String ACCESS_TOKEN = "access_token";
    public static final String REFRESH_TOKEN = "refresh_token";


    private static final String REFRESH_TOKEN_PATH = "/api/auth";

    private final AuthProperties properties;

    public AuthCookies(AuthProperties properties) {
        this.properties = properties;
    }

    public ResponseCookie accessToken(String token) {
        return build(ACCESS_TOKEN, token, "/", properties.jwt().accessTokenTtl());
    }

    public ResponseCookie refreshToken(String token) {
        return build(REFRESH_TOKEN, token, REFRESH_TOKEN_PATH, properties.jwt().refreshTokenTtl());
    }

    public ResponseCookie clearAccessToken() {
        return build(ACCESS_TOKEN, "", "/", Duration.ZERO);
    }

    public ResponseCookie clearRefreshToken() {
        return build(REFRESH_TOKEN, "", REFRESH_TOKEN_PATH, Duration.ZERO);
    }

    public static Optional<String> read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(StringUtils::hasText)
                .findFirst();
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge) {
        AuthProperties.Cookie cookie = properties.cookie();
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookie.secure())
                .sameSite(cookie.sameSite())
                .path(path)
                .maxAge(maxAge);
        if (StringUtils.hasText(cookie.domain())) {
            builder.domain(cookie.domain());
        }
        return builder.build();
    }
}
