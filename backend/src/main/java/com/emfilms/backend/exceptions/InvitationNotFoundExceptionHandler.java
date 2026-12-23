package com.emfilms.backend.exceptions;

public class InvitationNotFoundExceptionHandler extends RuntimeException {
    public InvitationNotFoundExceptionHandler(String message) {
        super(message);
    }
}
