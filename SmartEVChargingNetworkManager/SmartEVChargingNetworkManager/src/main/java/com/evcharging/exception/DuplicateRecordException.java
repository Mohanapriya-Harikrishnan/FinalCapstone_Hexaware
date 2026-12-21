package com.evcharging.exception;

/** A unique value (email, registration number, station name) is already in use. */
public class DuplicateRecordException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public DuplicateRecordException(String message) {
        super(message);
    }
}
