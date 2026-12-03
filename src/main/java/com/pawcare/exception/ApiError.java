package com.pawcare.exception;

import java.time.Instant;

/**
 * The one JSON shape every error response uses: { timestamp, status, error, message, path }.
 * It never contains a stack trace, SQL or an internal file path.
 */
public record ApiError(Instant timestamp, int status, String error, String message, String path) {
}
