package com.sprintforge.backend.dto;

import java.time.Instant;

/**
 * Enveloppe generique de toutes les reponses "succes" de l'API REST.
 * <p>
 * Combine deux specificites du langage dans un seul type : les generiques
 * (le type {@code T} des donnees utiles reste totalement libre) et les records
 * (immutabilite, egalite structurelle, syntaxe concise).
 *
 * @param success toujours {@code true} pour cette enveloppe (les erreurs passent par {@link ErrorResponse})
 * @param message message lisible, utile pour le debogage cote client
 * @param data    charge utile, generique
 * @param timestamp instant de generation de la reponse
 */
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data, Instant.now());
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }
}
