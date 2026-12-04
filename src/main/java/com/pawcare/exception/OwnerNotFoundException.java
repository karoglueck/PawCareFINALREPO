package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/** Thrown when no owner matches the requested ID or code. Maps to 404 Not Found. */
public class OwnerNotFoundException extends PawCareException {

    public OwnerNotFoundException(String identifier) {
        super(HttpStatus.NOT_FOUND, "Owner not found: " + identifier);
    }
}
