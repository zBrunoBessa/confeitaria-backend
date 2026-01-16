package com.brunobessa.confeitaria.exception;

public class DoceAlreadyExistsException extends RuntimeException {

  public DoceAlreadyExistsException(String message) {
    super(message);
  }

  public DoceAlreadyExistsException(String message, Throwable cause) {
    super(message, cause);
  }
}

