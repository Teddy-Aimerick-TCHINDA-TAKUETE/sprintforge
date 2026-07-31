package com.sprintforge.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Racine abstraite de toutes les exceptions metier de l'application.
 * <p>
 * Choix assume : ce sont des exceptions non verifiees ({@code RuntimeException}),
 * conformement a la position de Spring lui-meme (voir {@code DataAccessException})
 * - contrairement aux exceptions verifiees manipulees plus bas dans la couche reseau
 * du client bureau ({@code IOException}, {@code InterruptedException}), volontairement
 * conservees verifiees car elles representent des alea reseau que l'appelant doit
 * traiter explicitement.
 * <p>
 * Chaque sous-classe porte son propre {@link HttpStatus}, ce qui permet a
 * {@code GlobalExceptionHandler} de traduire n'importe quelle exception metier en
 * reponse HTTP correcte sans connaitre le detail de chaque cas.
 */
public abstract class ApplicationException extends RuntimeException {

    private final HttpStatus status;

    protected ApplicationException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
