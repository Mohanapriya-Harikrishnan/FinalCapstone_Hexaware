package com.evcharging.entity;

import java.math.BigDecimal;

/** R1 row, filled from the stored procedure sp_station_utilisation. */
public record StationUtilisation(int stationId, String stationName, String city,
                                 int chargerCount, long bookedMinutes, BigDecimal utilisationPct) {
}
