package org.example.bankproject.dto;

public record AuthResponse(
        String token,
        String email,
        String role,
        String refreshToken


) {
}
