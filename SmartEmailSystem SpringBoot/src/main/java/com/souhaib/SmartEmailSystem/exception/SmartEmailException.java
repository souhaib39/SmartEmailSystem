package com.souhaib.SmartEmailSystem.exception;

import org.springframework.http.HttpStatus;

public abstract class SmartEmailException extends RuntimeException {
    
    private final String errorCode;
    private final HttpStatus status;

    protected SmartEmailException(String message, String errorCode, HttpStatus status) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }
}