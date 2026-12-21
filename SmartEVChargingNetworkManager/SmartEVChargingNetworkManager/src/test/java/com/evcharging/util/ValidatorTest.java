package com.evcharging.util;

import com.evcharging.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorTest {

    private final LocalDateTime now = LocalDateTime.of(2030, 1, 1, 12, 0);

    @Test
    void emptyTextIsRejected() {
        assertThrows(InvalidInputException.class, () -> Validator.requireText("Name", "   "));
        assertThrows(InvalidInputException.class, () -> Validator.requireText("Name", null));
        assertDoesNotThrow(() -> Validator.requireText("Name", "Arun"));
    }

    @Test
    void badEmailIsRejected() {
        assertThrows(InvalidInputException.class, () -> Validator.requireEmail("arun.example.com"));
        assertThrows(InvalidInputException.class, () -> Validator.requireEmail(""));
        assertDoesNotThrow(() -> Validator.requireEmail("arun@example.com"));
    }

    @Test
    void zeroAndNegativeAmountsAreRejected() {
        assertThrows(InvalidInputException.class, () -> Validator.requirePositive("Energy", BigDecimal.ZERO));
        assertThrows(InvalidInputException.class, () -> Validator.requirePositive("Energy", new BigDecimal("-5")));
        assertDoesNotThrow(() -> Validator.requirePositive("Energy", new BigDecimal("0.5")));
    }

    @Test
    void timeSlotMustBeInTheFutureAndEndAfterStart() {
        assertThrows(InvalidInputException.class,
                () -> Validator.requireFutureSlot(now.plusHours(2), now.plusHours(1), now));   // end before start
        assertThrows(InvalidInputException.class,
                () -> Validator.requireFutureSlot(now.minusHours(1), now.plusHours(1), now));  // starts in the past
        assertDoesNotThrow(() -> Validator.requireFutureSlot(now.plusHours(1), now.plusHours(2), now));
    }
}
