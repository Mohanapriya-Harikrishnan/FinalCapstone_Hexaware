package com.evcharging.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ChargingSession {

    private int sessionId;
    private int reservationId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal energyKwh;
    private SessionStatus status;

    public ChargingSession() {
    }

    public ChargingSession(int sessionId, int reservationId, LocalDateTime startTime, LocalDateTime endTime, BigDecimal energyKwh, SessionStatus status) {
        this.sessionId = sessionId;
        this.reservationId = reservationId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.energyKwh = energyKwh;
        this.status = status;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getEnergyKwh() {
        return energyKwh;
    }

    public void setEnergyKwh(BigDecimal energyKwh) {
        this.energyKwh = energyKwh;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ChargingSession{id=" + sessionId + ", reservation=" + reservationId + ", energy=" + energyKwh + ", " + status + "}";
    }
}
