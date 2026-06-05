package com.reza.sels.exception;

/**
 * Thrown when a requested customer does not exist.
 */
public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(String message) {
        super(message);
    }
}
