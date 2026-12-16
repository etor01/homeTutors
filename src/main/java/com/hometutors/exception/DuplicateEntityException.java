package com.hometutors.exception;

/**
 * Thrown when saving an entity would break a uniqueness rule (e.g. two clients with one phone number).
 */
public class DuplicateEntityException extends HomeTutorsException {

    private static final long serialVersionUID = 1L;

    public DuplicateEntityException(String message) {
        super(message);
    }
}
