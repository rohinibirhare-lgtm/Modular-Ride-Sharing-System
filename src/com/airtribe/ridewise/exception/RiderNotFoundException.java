package com.airtribe.ridewise.exception;

/**
 * Thrown when a lookup is made for a rider ID that does not exist.
 */
public class RiderNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RiderNotFoundException(String message) {
        super(message);
    }
}
