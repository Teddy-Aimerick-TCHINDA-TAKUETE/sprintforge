package com.sprintforge.backend.exception;

import org.springframework.http.HttpStatus;

/** Levee quand une entite recherchee par identifiant (ou cle unique) n'existe pas. */
public class ResourceNotFoundException extends ApplicationException {

    public ResourceNotFoundException(String resourceName, Object identifier) {
        super("%s introuvable avec l'identifiant : %s".formatted(resourceName, identifier), HttpStatus.NOT_FOUND);
    }
}
