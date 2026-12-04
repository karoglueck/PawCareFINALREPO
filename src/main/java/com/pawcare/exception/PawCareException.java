package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/**
 * Base class of every business-rule error in PawCare.
 *
 * <p>Each subclass says which HTTP status it maps to, so {@link GlobalExceptionHandler} can turn
 * any of them into a clean error response without knowing the individual classes. Teammates add
 * their own exceptions (RecordLockedException, BudgetExceededException, ...) by extending this
 * class; the handler needs no change.
 */
public abstract class PawCareException extends RuntimeException {

    private final HttpStatus status;

    protected PawCareException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
