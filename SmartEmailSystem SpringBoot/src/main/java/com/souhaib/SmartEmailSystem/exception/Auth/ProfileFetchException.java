package com.souhaib.SmartEmailSystem.exception.Auth;

import org.springframework.http.HttpStatus;

import com.souhaib.SmartEmailSystem.exception.SmartEmailException;

public class ProfileFetchException extends SmartEmailException{

    public ProfileFetchException(String message) {
        super(message, "PROFILE FETCH", HttpStatus.UNAUTHORIZED);
    }
    
}
