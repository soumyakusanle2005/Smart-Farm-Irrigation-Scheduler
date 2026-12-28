package com.smartfarm.irrigation.config;

/**
 * Thrown when a requested entity is not found in MySQL.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
