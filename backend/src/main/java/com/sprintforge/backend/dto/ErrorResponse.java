package com.sprintforge.backend.dto;

import java.time.Instant;
import java.util.List;

/**
 * Corps de reponse standard pour toute erreur HTTP renvoyee par l'API.
 *
 * @param timestamp instant de l'erreur
 * @param status    code HTTP numerique (ex: 404)
 * @param error     libelle du statut HTTP (ex: "Not Found")
 * @param message   message explicatif destine au consommateur de l'API
 * @param path      chemin de la requete a l'origine de l'erreur
 * @param details   details complementaires (ex : erreurs de validation champ par champ)
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
    public ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, List.of());
    }
}
