package com.evcharging.exception;

/** The operation is not allowed in the current status (for example confirming a cancelled reservation). */
public class InvalidStateException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public InvalidStateException(String message) {
        super(message);
    }
}
