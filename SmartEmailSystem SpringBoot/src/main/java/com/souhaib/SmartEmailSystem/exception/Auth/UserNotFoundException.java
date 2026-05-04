package com.souhaib.SmartEmailSystem.exception.Auth;

import org.springframework.http.HttpStatus;

import com.souhaib.SmartEmailSystem.exception.SmartEmailException;

public class UserNotFoundException extends SmartEmailException {
    
    public UserNotFoundException(String email) {
        super("User not found: " + email, "USER_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}