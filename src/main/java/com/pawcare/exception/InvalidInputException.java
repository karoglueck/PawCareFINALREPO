package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when data breaks a basic rule, such as a blank name, a negative amount or an illegal state
 * change. Entities throw it from their constructors and methods so they can never hold invalid data.
 * Maps to 400 Bad Request.
 */
public class InvalidInputException extends PawCareException {

    public InvalidInputException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
