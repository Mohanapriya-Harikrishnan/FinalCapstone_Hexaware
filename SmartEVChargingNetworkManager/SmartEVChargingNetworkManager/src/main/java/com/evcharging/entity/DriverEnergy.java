package com.evcharging.entity;

import java.math.BigDecimal;

/** R3 row. */
public record DriverEnergy(int rank, int driverId, String driverName, int sessions, BigDecimal totalEnergyKwh) {
}
