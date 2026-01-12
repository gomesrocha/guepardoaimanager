package com.fabiogomesrocha.applicationTokenModule.dto;


import java.time.Instant;

public record TokenInfo(
        Long id,
        String scopes,
        Instant expiresAt,
        Instant revokedAt,
        Instant lastUsedAt,
        Instant createdAt
) {}