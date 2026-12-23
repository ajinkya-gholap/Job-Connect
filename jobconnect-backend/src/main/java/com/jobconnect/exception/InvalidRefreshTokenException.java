package com.jobconnect.exception;

/** One message for every case, so a caller cannot tell an unknown token from a revoked one. */
public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException() {
        super("Your session has expired. Please log in again.");
    }
}
