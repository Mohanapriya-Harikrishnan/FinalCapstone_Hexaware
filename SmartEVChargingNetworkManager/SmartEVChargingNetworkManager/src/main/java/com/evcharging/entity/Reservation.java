package com.evcharging.entity;

import java.time.LocalDateTime;

public class Reservation {

    private int reservationId;
    private int vehicleId;
    private int chargerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationStatus status;

    public Reservation() {
    }

    public Reservation(int reservationId, int vehicleId, int chargerId, LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status) {
        this.reservationId = reservationId;
        this.vehicleId = vehicleId;
        this.chargerId = chargerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getChargerId() {
        return chargerId;
    }

    public void setChargerId(int chargerId) {
        this.chargerId = chargerId;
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

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Reservation{id=" + reservationId + ", vehicle=" + vehicleId + ", charger=" + chargerId + ", " + startTime + " to " + endTime + ", " + status + "}";
    }
}
