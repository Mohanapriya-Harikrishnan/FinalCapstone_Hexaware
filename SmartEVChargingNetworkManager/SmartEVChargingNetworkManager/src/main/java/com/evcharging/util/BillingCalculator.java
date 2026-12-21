package com.evcharging.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Invoice maths. Money is always BigDecimal, never double. */
public class BillingCalculator {

    private BillingCalculator() {
    }

    /** energy delivered x rate per kWh, rounded to 2 decimals (paise). */
    public static BigDecimal calculateAmount(BigDecimal energyKwh, BigDecimal ratePerKwh) {
        return energyKwh.multiply(ratePerKwh).setScale(2, RoundingMode.HALF_UP);
    }
}
