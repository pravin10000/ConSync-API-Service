package com.graspear.conSync.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Binding for minio.* properties in secret.yaml. */
@ConfigurationProperties(prefix = "minio")
@Validated
public record MinioProperties(
    @NotBlank String url,
    @NotBlank String accessKey,
    @NotBlank String secretKey,
    @NotBlank String bucket) {}
