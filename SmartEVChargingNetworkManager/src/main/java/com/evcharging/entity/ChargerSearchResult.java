package com.evcharging.entity;

import java.math.BigDecimal;

/**
 * One row of the charger search (FR3). It is a read model that joins
 * charger, station and connector_type, so it has no table of its own.
 */
public class ChargerSearchResult {

    private int chargerId;
    private String stationName;
    private String city;
    private String connectorType;
    private BigDecimal powerKw;
    private BigDecimal ratePerKwh;
    private ChargerStatus status;

    public ChargerSearchResult() {
    }

    public ChargerSearchResult(int chargerId, String stationName, String city, String connectorType,
                               BigDecimal powerKw, BigDecimal ratePerKwh, ChargerStatus status) {
        this.chargerId = chargerId;
        this.stationName = stationName;
        this.city = city;
        this.connectorType = connectorType;
        this.powerKw = powerKw;
        this.ratePerKwh = ratePerKwh;
        this.status = status;
    }

    public int getChargerId() {
        return chargerId;
    }

    public void setChargerId(int chargerId) {
        this.chargerId = chargerId;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getConnectorType() {
        return connectorType;
    }

    public void setConnectorType(String connectorType) {
        this.connectorType = connectorType;
    }

    public BigDecimal getPowerKw() {
        return powerKw;
    }

    public void setPowerKw(BigDecimal powerKw) {
        this.powerKw = powerKw;
    }

    public BigDecimal getRatePerKwh() {
        return ratePerKwh;
    }

    public void setRatePerKwh(BigDecimal ratePerKwh) {
        this.ratePerKwh = ratePerKwh;
    }

    public ChargerStatus getStatus() {
        return status;
    }

    public void setStatus(ChargerStatus status) {
        this.status = status;
    }
}
