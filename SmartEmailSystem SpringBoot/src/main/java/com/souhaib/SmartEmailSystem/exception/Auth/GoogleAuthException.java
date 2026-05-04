package com.souhaib.SmartEmailSystem.exception.Auth;


import org.springframework.http.HttpStatus;

import com.souhaib.SmartEmailSystem.exception.SmartEmailException;

public class GoogleAuthException extends SmartEmailException {
    
    public GoogleAuthException(String message) {
        super(message, "GOOGLE_AUTH_ERROR", HttpStatus.UNAUTHORIZED);
    }
}