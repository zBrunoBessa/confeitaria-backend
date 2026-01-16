package com.brunobessa.confeitaria.exception;

public class DoceNotFoundException extends RuntimeException {

  public DoceNotFoundException(String message) {
    super(message);
  }

  public DoceNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}

