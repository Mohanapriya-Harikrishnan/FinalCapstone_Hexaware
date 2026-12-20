package com.evcharging.service;

import com.evcharging.entity.Reservation;
import com.evcharging.exception.EVChargingException;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    int reserveCharger(int vehicleId, int chargerId, LocalDateTime start, LocalDateTime end)
            throws EVChargingException;

    void confirmReservation(int reservationId) throws EVChargingException;

    void cancelReservation(int reservationId) throws EVChargingException;

    Reservation getReservation(int reservationId) throws EVChargingException;

    List<Reservation> getReservationsByDriver(int driverId) throws EVChargingException;
}
