package com.hometutors.exception;

/**
 * Thrown when input data breaks a domain invariant (blank name, negative rate, etc.).
 */
public class ValidationException extends HomeTutorsException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
