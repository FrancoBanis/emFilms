package com.emfilms.backend.exceptions;

public class EmailException extends RuntimeException {
  public EmailException(String message) {
    super(message);
  }
}
