package com.souhaib.SmartEmailSystem.exception.Auth;

import org.springframework.http.HttpStatus;

import com.souhaib.SmartEmailSystem.exception.SmartEmailException;

public class EncryptionException extends SmartEmailException {
    
    public EncryptionException(String message) {
        super(message, "ENCRYPTION_ERROR", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
