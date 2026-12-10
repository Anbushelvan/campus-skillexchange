package com.campus.skill_exchange.exception;

/**
 * Exception thrown when attempting to create a duplicate record
 * (e.g. duplicate email, duplicate pending request, duplicate feedback).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
