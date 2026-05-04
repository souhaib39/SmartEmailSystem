package com.souhaib.SmartEmailSystem.exception.Auth;

import org.springframework.http.HttpStatus;

import com.souhaib.SmartEmailSystem.exception.SmartEmailException;

public class TokenExchangeException extends SmartEmailException {
    
    public TokenExchangeException(String message) {
        super(message, "TOKEN_EXCHANGE_FAILED", HttpStatus.BAD_REQUEST);
    }
}