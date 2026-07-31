package com.sprintforge.backend.exception;

import org.springframework.http.HttpStatus;

/** Levee quand un utilisateur authentifie tente une operation que son role ne permet pas. */
public class UnauthorizedOperationException extends ApplicationException {

    public UnauthorizedOperationException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
