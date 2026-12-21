package com.evcharging.exception;

/** BR3: a charger under maintenance cannot be reserved. */
public class ChargerUnderMaintenanceException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public ChargerUnderMaintenanceException(String message) {
        super(message);
    }
}
