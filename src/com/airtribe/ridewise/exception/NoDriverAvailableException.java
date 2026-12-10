package com.airtribe.ridewise.exception;

/**
 * Thrown when a {@code RideMatchingStrategy} cannot find any available
 * driver for a ride request.
 */
public class NoDriverAvailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoDriverAvailableException(String message) {
        super(message);
    }
}
