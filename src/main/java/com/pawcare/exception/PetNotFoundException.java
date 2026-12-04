package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/** Thrown when no pet matches the requested ID, code or microchip number. Maps to 404 Not Found. */
public class PetNotFoundException extends PawCareException {

    public PetNotFoundException(String identifier) {
        super(HttpStatus.NOT_FOUND, "Pet not found: " + identifier);
    }
}
