package com.evcharging.service.impl;

import com.evcharging.dao.ChargerDao;
import com.evcharging.dao.DaoSupport;
import com.evcharging.dao.DriverDao;
import com.evcharging.dao.ReservationDao;
import com.evcharging.dao.VehicleDao;
import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.Reservation;
import com.evcharging.entity.ReservationStatus;
import com.evcharging.exception.ChargerUnderMaintenanceException;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.IncompatibleConnectorException;
import com.evcharging.exception.InvalidStateException;
import com.evcharging.exception.ReservationOverlapException;
import com.evcharging.service.ReservationService;
import com.evcharging.util.Validator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationServiceImpl implements ReservationService {

    private final Connection connection;
    private final ChargerDao chargerDao;
    private final DriverDao driverDao;
    private final VehicleDao vehicleDao;
    private final ReservationDao reservationDao;

    public ReservationServiceImpl(Connection connection, ChargerDao chargerDao, DriverDao driverDao,
                                  VehicleDao vehicleDao, ReservationDao reservationDao) {
        this.connection = connection;
        this.chargerDao = chargerDao;
        this.driverDao = driverDao;
        this.vehicleDao = vehicleDao;
        this.reservationDao = reservationDao;
    }

    @Override
    public int reserveCharger(int vehicleId, int chargerId, LocalDateTime start, LocalDateTime end)
            throws EVChargingException {
        Validator.requireFutureSlot(start, end, LocalDateTime.now());

        try {
            connection.setAutoCommit(false);

            ChargerStatus status = chargerDao.lockStatus(chargerId);
            int connectorTypeId = chargerDao.getConnectorTypeId(chargerId);
            vehicleDao.requireExists(vehicleId);

            if (status == ChargerStatus.MAINTENANCE) {
                throw new ChargerUnderMaintenanceException("Charger " + chargerId + " is under maintenance");
            }
            if (!vehicleDao.supportsConnector(vehicleId, connectorTypeId)) {
                throw new IncompatibleConnectorException(
                        "Vehicle " + vehicleId + " does not support the connector type of charger " + chargerId);
            }
            if (reservationDao.hasOverlap(chargerId, start, end)) {
                throw new ReservationOverlapException(
                        "Charger " + chargerId + " is already reserved during that time");
            }

            int id = reservationDao.insert(vehicleId, chargerId, start, end);
            connection.commit();
            return id;
        } catch (SQLException e) {
            rollbackQuietly();
            throw DaoSupport.translate(e, null);
        } catch (EVChargingException e) {
            rollbackQuietly();
            throw e;
        } finally {
            restoreAutoCommit();
        }
    }

    @Override
    public void confirmReservation(int reservationId) throws EVChargingException {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() != ReservationStatus.REQUESTED) {
            throw new InvalidStateException("Only a REQUESTED reservation can be confirmed (this one is "
                    + reservation.getStatus() + ")");
        }
        if (chargerDao.getStatus(reservation.getChargerId()) == ChargerStatus.MAINTENANCE) {
            throw new ChargerUnderMaintenanceException(
                    "Charger " + reservation.getChargerId() + " is under maintenance");
        }
        reservationDao.updateStatus(reservationId, ReservationStatus.CONFIRMED);
    }

    @Override
    public void cancelReservation(int reservationId) throws EVChargingException {
        Reservation reservation = getReservation(reservationId);
        ReservationStatus current = reservation.getStatus();
        if (current != ReservationStatus.REQUESTED && current != ReservationStatus.CONFIRMED) {
            throw new InvalidStateException("A " + current + " reservation cannot be cancelled");
        }
        if (reservationDao.sessionExists(reservationId)) {
            throw new InvalidStateException("Charging has already started for this reservation");
        }
        reservationDao.updateStatus(reservationId, ReservationStatus.CANCELLED);
    }

    @Override
    public Reservation getReservation(int reservationId) throws EVChargingException {
        return reservationDao.getById(reservationId);
    }

    @Override
    public List<Reservation> getReservationsByDriver(int driverId) throws EVChargingException {
        driverDao.getById(driverId);
        return reservationDao.getByDriver(driverId);
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            System.err.println("Rollback failed: " + e.getMessage());
        }
    }

    private void restoreAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            System.err.println("Could not restore auto-commit: " + e.getMessage());
        }
    }
}
