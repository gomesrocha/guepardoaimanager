package com.fabiogomesrocha.applicationTokenModule.dto;
import java.time.Instant;

public record CreateTokenRequest(String scopes, Instant expiresAt) {
}
