package br.com.fiap.orbitalguard.dto;

public record AuthResponse(
        String token,
        String username,
        String role,
        long expiresInMs
) {
}
