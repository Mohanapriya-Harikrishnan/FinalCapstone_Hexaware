package com.evcharging.exception;

/** BR1: the charger is already reserved for an overlapping time slot. */
public class ReservationOverlapException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public ReservationOverlapException(String message) {
        super(message);
    }
}
