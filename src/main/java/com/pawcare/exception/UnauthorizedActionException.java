package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a user acts outside their role, for example a groomer opening a medical record or a
 * vet editing another vet's surgery record. Maps to 403 Forbidden.
 */
public class UnauthorizedActionException extends PawCareException {

    public UnauthorizedActionException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
