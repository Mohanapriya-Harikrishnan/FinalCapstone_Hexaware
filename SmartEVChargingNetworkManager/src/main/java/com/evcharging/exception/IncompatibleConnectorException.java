package com.evcharging.exception;

/** BR2: the vehicle does not support the connector type of the charger. */
public class IncompatibleConnectorException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public IncompatibleConnectorException(String message) {
        super(message);
    }
}
