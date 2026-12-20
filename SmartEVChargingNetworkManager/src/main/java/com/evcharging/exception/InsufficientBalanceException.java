package com.evcharging.exception;

/** BR4: the wallet balance is lower than the invoice amount. */
public class InsufficientBalanceException extends EVChargingException {

    private static final long serialVersionUID = 1L;

    public InsufficientBalanceException(String message) {
        super(message);
    }
}
