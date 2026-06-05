package com.reza.sels.exception;

/**
 * Thrown when a sale cannot be completed due to insufficient product stock.
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
