package com.sprintforge.backend.exception;

import org.springframework.http.HttpStatus;

/** Levee lors d'une violation d'unicite metier (nom d'utilisateur, email, nom de projet...). */
public class DuplicateResourceException extends ApplicationException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
