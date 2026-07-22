package com.pratik.agriinventory.auth.dto;

public record LoginResponse(
        String token,
        String tokenType,
        String username,
        long expiresInMs
) {
    public static LoginResponse of(String token, String username, long expiresInMs) {
        return new LoginResponse(token, "Bearer", username, expiresInMs);
    }
}
