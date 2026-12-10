package com.airtribe.ridewise.exception;

/**
 * Thrown when a lookup is made for a driver ID that does not exist.
 */
public class DriverNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DriverNotFoundException(String message) {
        super(message);
    }
}
