package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a staff member tries to change a pet record that another staff member has locked. Maps to 423 Locked. */
public class RecordLockedException extends PawCareException {

    public RecordLockedException(String message) {
        super(HttpStatus.LOCKED, message);
    }
}
