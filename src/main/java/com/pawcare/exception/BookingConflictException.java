package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/** Thrown when an appointment would overlap another one for the same staff member or room. Maps to 409 Conflict. */
public class BookingConflictException extends PawCareException {

    public BookingConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
