package com.graspear.conSync.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Binding for jwt.* properties in secret.yaml. */
@ConfigurationProperties(prefix = "jwt")
@Validated
public record JwtProperties(@NotBlank String secret, long expirationMs) {}
