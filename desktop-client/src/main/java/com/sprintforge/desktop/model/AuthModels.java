package com.sprintforge.desktop.model;

/**
 * Records miroirs des DTOs d'authentification du backend. Le client ne partage
 * aucune classe Java avec le serveur (aucune dependance entre les deux modules
 * Maven) : ces records sont la representation locale du contrat JSON echange.
 */
public final class AuthModels {

    private AuthModels() {
    }

    public record LoginRequest(String username, String password) {
    }

    public record RegisterRequest(String username, String email, String password) {
    }

    public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                                String username, String role) {
    }
}
