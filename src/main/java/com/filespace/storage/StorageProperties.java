package com.filespace.storage;

import java.net.URI;
import java.time.Duration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;


@Validated
@ConfigurationProperties("app.storage")
public record StorageProperties(
        @NotBlank String bucket,
        @NotNull URI endpoint,
        @NotBlank String region,
        @NotBlank String accessKeyId,
        @NotBlank String secretAccessKey,
        @NotNull Duration downloadUrlTtl) {
}
