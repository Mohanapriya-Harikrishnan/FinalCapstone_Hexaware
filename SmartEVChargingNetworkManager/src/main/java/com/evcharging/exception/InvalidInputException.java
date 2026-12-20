package com.evcharging.exception;

/** Input failed validation (empty text, negative number, bad time slot and so on). */
public class InvalidInputException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
