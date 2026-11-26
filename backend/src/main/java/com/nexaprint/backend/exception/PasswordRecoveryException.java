package com.nexaprint.backend.exception;

import org.springframework.http.HttpStatus;

public class PasswordRecoveryException extends RuntimeException {
    private final HttpStatus status;
    public PasswordRecoveryException(HttpStatus status, String message) {
        super(message); this.status = status;
    }
    public HttpStatus getStatus() { return status; }
}
