package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when something that must be unique already exists: a username or email that is already
 * registered, a microchip number used by another pet, a second invoice for the same visit.
 * Maps to 409 Conflict.
 */
public class DuplicateEntryException extends PawCareException {

    public DuplicateEntryException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
