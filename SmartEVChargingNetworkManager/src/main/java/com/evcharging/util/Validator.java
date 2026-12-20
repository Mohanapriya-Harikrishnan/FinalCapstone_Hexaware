package com.evcharging.util;

import com.evcharging.exception.InvalidInputException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Input checks shared by the menu and the service. Each one throws InvalidInputException. */
public class Validator {

    private Validator() {
    }

    public static void requireText(String fieldName, String value) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty");
        }
    }

    public static void requirePositive(String fieldName, BigDecimal value) throws InvalidInputException {
        if (value == null || value.signum() <= 0) {
            throw new InvalidInputException(fieldName + " must be greater than zero");
        }
    }

    public static void requireNotNegative(String fieldName, BigDecimal value) throws InvalidInputException {
        if (value == null || value.signum() < 0) {
            throw new InvalidInputException(fieldName + " cannot be negative");
        }
    }

    public static void requireEmail(String email) throws InvalidInputException {
        requireText("Email", email);
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidInputException("Email '" + email + "' is not a valid address");
        }
    }

    public static void requirePhone(String phone) throws InvalidInputException {
        // phone is optional; if given it must be 10 digits
        if (phone != null && !phone.isBlank() && !phone.matches("\\d{10}")) {
            throw new InvalidInputException("Phone number must be 10 digits");
        }
    }

    public static void requireFutureSlot(LocalDateTime start, LocalDateTime end, LocalDateTime now)
            throws InvalidInputException {
        if (start == null || end == null) {
            throw new InvalidInputException("Start and end time are required");
        }
        if (!end.isAfter(start)) {
            throw new InvalidInputException("End time must be after the start time");
        }
        if (!start.isAfter(now)) {
            throw new InvalidInputException("The slot must start in the future");
        }
    }
}
