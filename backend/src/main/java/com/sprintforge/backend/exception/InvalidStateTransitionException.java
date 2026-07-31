package com.sprintforge.backend.exception;

import org.springframework.http.HttpStatus;

/** Levee lorsque la machine a etats de {@code TaskStatus} refuse une transition. */
public class InvalidStateTransitionException extends ApplicationException {

    public InvalidStateTransitionException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
