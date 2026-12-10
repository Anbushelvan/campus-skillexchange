package com.campus.skill_exchange.exception;

/**
 * Exception thrown when a requested entity (User, Skill, Session, Request) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
