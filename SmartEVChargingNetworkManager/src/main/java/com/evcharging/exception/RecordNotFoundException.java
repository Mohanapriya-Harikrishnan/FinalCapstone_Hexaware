package com.evcharging.exception;

/** No row exists for the id that was given. */
public class RecordNotFoundException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(message);
    }
}
