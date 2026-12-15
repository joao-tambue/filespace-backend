package com.filespace.security;

import java.time.Duration;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("app.auth")
public record AuthProperties(@NotNull Jwt jwt, @NotNull Cookie cookie, @NotNull List<String> allowedOrigins) {




    public record Jwt(@NotBlank @Size(min = 44) String secret,
                      @NotNull Duration accessTokenTtl,
                      @NotNull Duration refreshTokenTtl) {
    }






    public record Cookie(boolean secure, @NotBlank String sameSite, String domain) {
    }
}
