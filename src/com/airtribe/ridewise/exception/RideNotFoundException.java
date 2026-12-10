package com.airtribe.ridewise.exception;

/**
 * Thrown when a lookup is made for a ride ID that does not exist.
 */
public class RideNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RideNotFoundException(String message) {
        super(message);
    }
}
