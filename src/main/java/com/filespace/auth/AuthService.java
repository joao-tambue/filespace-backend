package com.filespace.auth;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.filespace.auth.dto.LoginRequest;
import com.filespace.auth.dto.RegisterRequest;
import com.filespace.security.JwtService;
import com.filespace.shared.exception.ConflictException;
import com.filespace.shared.exception.ResourceNotFoundException;
import com.filespace.shared.exception.UnauthorizedException;
import com.filespace.user.User;
import com.filespace.user.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthSession register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = userRepository.save(
                new User(request.name().strip(), email, passwordEncoder.encode(request.password())));
        return startSession(user);
    }

    @Transactional
    public AuthSession login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))

                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        return startSession(user);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthSession refresh(String refreshToken) {
        return startSession(refreshTokenService.consume(refreshToken));
    }

    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }

    @Transactional(readOnly = true)
    public User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AuthSession startSession(User user) {
        return new AuthSession(user, jwtService.generateAccessToken(user), refreshTokenService.issue(user));
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase();
    }
}
