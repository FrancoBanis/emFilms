package com.emfilms.backend.exceptions;

public class EmailExceptionHandler extends RuntimeException{
    public EmailExceptionHandler (String message) {
        super(message);
    }
}
