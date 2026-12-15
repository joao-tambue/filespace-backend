package com.filespace.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.filespace.auth.dto.LoginRequest;
import com.filespace.auth.dto.RegisterRequest;
import com.filespace.auth.dto.UserResponse;
import com.filespace.security.AuthCookies;
import com.filespace.security.AuthenticatedUser;
import com.filespace.shared.exception.UnauthorizedException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthCookies authCookies;

    public AuthController(AuthService authService, AuthCookies authCookies) {
        this.authService = authService;
        this.authCookies = authCookies;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withSessionCookies(HttpStatus.CREATED, authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return withSessionCookies(HttpStatus.OK, authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<UserResponse> refresh(HttpServletRequest request) {
        String refreshToken = AuthCookies.read(request, AuthCookies.REFRESH_TOKEN)
                .orElseThrow(() -> new UnauthorizedException("Missing refresh token"));
        return withSessionCookies(HttpStatus.OK, authService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        AuthCookies.read(request, AuthCookies.REFRESH_TOKEN).ifPresent(authService::logout);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookies.clearAccessToken().toString())
                .header(HttpHeaders.SET_COOKIE, authCookies.clearRefreshToken().toString())
                .build();
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return UserResponse.from(authService.getUser(user.id()));
    }

    private ResponseEntity<UserResponse> withSessionCookies(HttpStatus status, AuthSession session) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, authCookies.accessToken(session.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, authCookies.refreshToken(session.refreshToken()).toString())
                .body(UserResponse.from(session.user()));
    }
}
