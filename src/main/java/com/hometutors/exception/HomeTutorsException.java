package com.hometutors.exception;

/**
 * Root of the application's unchecked exception hierarchy, so callers
 * (e.g. the console layer) can handle every domain failure in one place.
 */
public abstract class HomeTutorsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected HomeTutorsException(String message) {
        super(message);
    }
}
