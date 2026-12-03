package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/** Thrown when an appointment, visit, invoice, ... with the requested id does not exist. Maps to 404 Not Found. */
public class NotFoundException extends PawCareException {

    public NotFoundException(String what, Long id) {
        super(HttpStatus.NOT_FOUND, what + " not found: " + id);
    }
}
