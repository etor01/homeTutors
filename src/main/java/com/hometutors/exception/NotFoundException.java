package com.hometutors.exception;

/**
 * Thrown when a requested entity does not exist.
 */
public class NotFoundException extends HomeTutorsException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String entityName, long id) {
        super("%s with id %d was not found".formatted(entityName, id));
    }
}
