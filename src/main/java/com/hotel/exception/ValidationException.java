package com.hotel.exception;

/**
 * Indicates invalid input or a violation of a business rule.
 */
public class ValidationException extends RuntimeException {
    /**
     * Constructs a validation exception with a descriptive message.
     *
     * @param message the validation error message
     */
    public ValidationException (String message) {
        super (message);
    }
}