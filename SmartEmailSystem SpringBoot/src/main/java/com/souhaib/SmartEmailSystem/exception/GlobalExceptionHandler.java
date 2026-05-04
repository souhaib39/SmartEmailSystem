package com.souhaib.SmartEmailSystem.exception;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.souhaib.SmartEmailSystem.dto.response.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
     @ExceptionHandler(SmartEmailException.class)
    public ResponseEntity<ErrorResponse> handleSmartEmail(SmartEmailException e) {
        log.warn("[{}] {}: {}", e.getClass().getSimpleName(), e.getErrorCode(), e.getMessage());
        
        return ResponseEntity
            .status(e.getStatus())
            .body(ErrorResponse.builder()   // error
                .success(false)
                .errorCode(e.getErrorCode())
                .message(e.getMessage())
                .timestamp(Instant.now())
                .build());
    }
}
