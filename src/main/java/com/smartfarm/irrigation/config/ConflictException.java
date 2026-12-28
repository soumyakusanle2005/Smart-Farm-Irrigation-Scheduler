package com.smartfarm.irrigation.config;

/**
 * Thrown when an operation conflicts with existing database constraints or duplicates.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
