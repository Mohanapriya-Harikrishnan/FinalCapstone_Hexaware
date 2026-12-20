package com.evcharging.entity;

import java.math.BigDecimal;

/** R2 row. */
public record CityRevenue(String city, int invoiceCount, BigDecimal revenue) {
}
