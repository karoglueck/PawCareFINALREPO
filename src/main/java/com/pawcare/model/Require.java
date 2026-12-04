package com.pawcare.model;

import com.pawcare.exception.InvalidInputException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Small guard helpers so entities can never hold invalid data. Package-private on purpose: only the
 * model classes use it. Every failed check throws {@link InvalidInputException}.
 */
final class Require {

    private Require() {
    }

    static <T> T notNull(T value, String field) {
        if (value == null) {
            throw new InvalidInputException(field + " is required");
        }
        return value;
    }

    static String notBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(field + " must not be blank");
        }
        return value.trim();
    }

    /** Optional text: blank becomes null, otherwise trimmed. */
    static String optional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    static String email(String value) {
        String trimmed = notBlank(value, "email");
        if (!trimmed.contains("@")) {
            throw new InvalidInputException("email must contain '@'");
        }
        return trimmed;
    }

    /** Money: required, never negative, always stored with 2 decimals. Never use double for money. */
    static BigDecimal money(BigDecimal value, String field) {
        notNull(value, field);
        if (value.signum() < 0) {
            throw new InvalidInputException(field + " must not be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal positive(BigDecimal value, String field) {
        notNull(value, field);
        if (value.signum() <= 0) {
            throw new InvalidInputException(field + " must be greater than zero");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    static int atLeast(int value, int minimum, String field) {
        if (value < minimum) {
            throw new InvalidInputException(field + " must be at least " + minimum);
        }
        return value;
    }
}
