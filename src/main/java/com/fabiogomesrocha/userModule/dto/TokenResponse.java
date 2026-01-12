package com.fabiogomesrocha.userModule.dto;

public record TokenResponse(String accessToken, long expiresIn) {
}
