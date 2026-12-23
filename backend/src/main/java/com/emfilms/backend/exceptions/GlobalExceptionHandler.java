package com.emfilms.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleValidation (MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(
                e -> errors.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(Map.of("errors", errors));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", ex.getMessage()));
    }
    @ExceptionHandler (EmailExceptionHandler.class)
    public ResponseEntity<Map<String, String>> handleEmailExists(EmailExceptionHandler ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message",ex.getMessage()));
    }
    @ExceptionHandler(InvalidInvitationExceptionHandler.class)
    public ResponseEntity<Map<String,String>> handleInvalidInvitation(InvalidInvitationExceptionHandler ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", ex.getMessage()));
    }
    @ExceptionHandler(InvitationNotFoundExceptionHandler.class)
    public ResponseEntity<Map<String,String>> handleInvitationNotFound (InvitationNotFoundExceptionHandler ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", ex.getMessage()));
    }
}
