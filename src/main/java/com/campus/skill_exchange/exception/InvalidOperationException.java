package com.campus.skill_exchange.exception;

/**
 * Exception thrown when a business rule or validation constraint is violated
 * (e.g. sending request to oneself, scheduling session for non-accepted request, duplicate feedback).
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
