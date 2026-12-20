package com.evcharging.exception;

/** Base class for every application-specific error, so the menu can catch them in one place. */
public class EVChargingException extends Exception {

    private static final long serialVersionUID = 1L;

    public EVChargingException(String message) {
        super(message);
    }

    public EVChargingException(String message, Throwable cause) {
        super(message, cause);
    }
}
