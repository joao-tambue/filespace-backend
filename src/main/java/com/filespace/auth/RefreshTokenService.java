package com.filespace.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.filespace.security.AuthProperties;
import com.filespace.shared.exception.UnauthorizedException;
import com.filespace.user.User;





@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository repository;
    private final AuthProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository repository, AuthProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public String issue(User user) {
        String token = generateToken();
        Instant expiresAt = Instant.now().plus(properties.jwt().refreshTokenTtl());
        repository.save(new RefreshToken(user, hash(token), expiresAt));
        return token;
    }


    @Transactional(noRollbackFor = UnauthorizedException.class)
    public User consume(String token) {
        Instant now = Instant.now();
        RefreshToken stored = repository.findByTokenHash(hash(token))
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!stored.isActive(now)) {
            repository.revokeAllForUser(stored.getUser().getId(), now);
            throw new UnauthorizedException("Refresh token expired or already used");
        }
        stored.revoke(now);
        return stored.getUser();
    }

    @Transactional
    public void revoke(String token) {
        repository.findByTokenHash(hash(token)).ifPresent(stored -> stored.revoke(Instant.now()));
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
