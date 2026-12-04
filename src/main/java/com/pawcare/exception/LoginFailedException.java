package com.pawcare.exception;

import org.springframework.http.HttpStatus;

/** Thrown for a wrong username/password, or when a page needs a login and nobody is logged in. Maps to 401 Unauthorized. */
public class LoginFailedException extends PawCareException {

    public LoginFailedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
