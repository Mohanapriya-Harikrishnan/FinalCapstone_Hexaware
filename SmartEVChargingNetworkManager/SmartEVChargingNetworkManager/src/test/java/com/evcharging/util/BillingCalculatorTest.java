package com.evcharging.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillingCalculatorTest {

    @Test
    void amountIsEnergyTimesRate() {
        assertEquals("180.00", BillingCalculator.calculateAmount(new BigDecimal("10"), new BigDecimal("18.00")).toPlainString());
    }

    @Test
    void amountWithDecimalEnergy() {
        assertEquals("93.75", BillingCalculator.calculateAmount(new BigDecimal("7.5"), new BigDecimal("12.50")).toPlainString());
    }

    @Test
    void amountIsRoundedHalfUpToTwoDecimals() {
        // 3.333 x 3.00 = 9.999 which must become 10.00, and 1.005 x 10 = 10.050 stays 10.05
        assertEquals("10.00", BillingCalculator.calculateAmount(new BigDecimal("3.333"), new BigDecimal("3.00")).toPlainString());
        assertEquals("10.05", BillingCalculator.calculateAmount(new BigDecimal("1.005"), new BigDecimal("10")).toPlainString());
    }
}
