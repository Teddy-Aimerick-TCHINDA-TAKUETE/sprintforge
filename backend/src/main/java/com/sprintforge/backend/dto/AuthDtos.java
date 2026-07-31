package com.sprintforge.backend.dto;

import com.sprintforge.backend.annotation.StrongPassword;
import com.sprintforge.backend.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Regroupe, sous forme de records imbriques, les DTOs lies a l'authentification.
 * <p>
 * Ce regroupement en "espace de nommage" (une classe utilitaire finale non
 * instanciable portant des records statiques publics) est un choix d'organisation
 * deliberé : il limite le nombre de fichiers pour des DTOs etroitement lies,
 * tout en gardant chaque record utilisable ailleurs via {@code AuthDtos.LoginRequest}.
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Le nom d'utilisateur est obligatoire")
            @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caracteres")
            String username,

            @NotBlank(message = "L'email est obligatoire")
            @Email(message = "L'email doit etre valide")
            String email,

            @NotBlank(message = "Le mot de passe est obligatoire")
            @StrongPassword
            String password
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "Le nom d'utilisateur est obligatoire")
            String username,

            @NotBlank(message = "Le mot de passe est obligatoire")
            String password
    ) {
    }

    public record AuthResponse(
            String accessToken,
            String tokenType,
            long expiresInSeconds,
            String username,
            Role role
    ) {
    }
}
