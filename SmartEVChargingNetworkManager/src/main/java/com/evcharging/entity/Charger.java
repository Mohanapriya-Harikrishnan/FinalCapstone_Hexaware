package com.evcharging.entity;

import java.math.BigDecimal;

public class Charger {

    private int chargerId;
    private int stationId;
    private int connectorTypeId;
    private BigDecimal powerKw;
    private BigDecimal ratePerKwh;
    private ChargerStatus status;

    public Charger() {
    }

    public Charger(int chargerId, int stationId, int connectorTypeId, BigDecimal powerKw, BigDecimal ratePerKwh, ChargerStatus status) {
        this.chargerId = chargerId;
        this.stationId = stationId;
        this.connectorTypeId = connectorTypeId;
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

    public int getStationId() {
        return stationId;
    }

    public void setStationId(int stationId) {
        this.stationId = stationId;
    }

    public int getConnectorTypeId() {
        return connectorTypeId;
    }

    public void setConnectorTypeId(int connectorTypeId) {
        this.connectorTypeId = connectorTypeId;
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

    @Override
    public String toString() {
        return "Charger{id=" + chargerId + ", station=" + stationId + ", connector=" + connectorTypeId + ", kw=" + powerKw + ", status=" + status + "}";
    }
}
