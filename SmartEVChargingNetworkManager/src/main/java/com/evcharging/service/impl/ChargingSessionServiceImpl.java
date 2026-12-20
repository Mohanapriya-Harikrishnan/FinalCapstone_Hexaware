package com.evcharging.service.impl;

import com.evcharging.dao.ChargerDao;
import com.evcharging.dao.ChargingSessionDao;
import com.evcharging.dao.DaoSupport;
import com.evcharging.dao.DriverDao;
import com.evcharging.dao.InvoiceDao;
import com.evcharging.dao.ReservationDao;
import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.Invoice;
import com.evcharging.entity.Reservation;
import com.evcharging.entity.ReservationStatus;
import com.evcharging.entity.SessionStatus;
import com.evcharging.exception.ChargerUnderMaintenanceException;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.InsufficientBalanceException;
import com.evcharging.exception.InvalidStateException;
import com.evcharging.service.ChargingSessionService;
import com.evcharging.util.BillingCalculator;
import com.evcharging.util.Validator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ChargingSessionServiceImpl implements ChargingSessionService {

    private final Connection connection;
    private final ChargingSessionDao chargingSessionDao;
    private final ReservationDao reservationDao;
    private final ChargerDao chargerDao;
    private final DriverDao driverDao;
    private final InvoiceDao invoiceDao;

    public ChargingSessionServiceImpl(Connection connection, ChargingSessionDao chargingSessionDao,
                                      ReservationDao reservationDao, ChargerDao chargerDao,
                                      DriverDao driverDao, InvoiceDao invoiceDao) {
        this.connection = connection;
        this.chargingSessionDao = chargingSessionDao;
        this.reservationDao = reservationDao;
        this.chargerDao = chargerDao;
        this.driverDao = driverDao;
        this.invoiceDao = invoiceDao;
    }

    @Override
    public int startSession(int reservationId) throws EVChargingException {
        Reservation reservation = reservationDao.getById(reservationId);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidStateException("Charging can only start for a CONFIRMED reservation (this one is "
                    + reservation.getStatus() + ")");
        }
        if (chargerDao.getStatus(reservation.getChargerId()) == ChargerStatus.MAINTENANCE) {
            throw new ChargerUnderMaintenanceException(
                    "Charger " + reservation.getChargerId() + " is under maintenance");
        }
        if (reservationDao.sessionExists(reservationId)) {
            throw new InvalidStateException("A session already exists for this reservation");
        }
        return chargingSessionDao.insert(reservationId, LocalDateTime.now());
    }

    @Override
    public Invoice endSession(int sessionId, BigDecimal energyKwh) throws EVChargingException {
        Validator.requirePositive("Energy delivered (kWh)", energyKwh);

        try {
            connection.setAutoCommit(false);

            ChargingSessionDao.BillingData billing = chargingSessionDao.getBillingDataForUpdate(sessionId);
            if (billing.status() == SessionStatus.COMPLETED) {
                throw new InvalidStateException("Session " + sessionId + " has already ended");
            }

            BigDecimal amount = BillingCalculator.calculateAmount(energyKwh, billing.ratePerKwh());
            BigDecimal balance = driverDao.readWalletForUpdate(billing.driverId());
            if (balance.compareTo(amount) < 0) {
                throw new InsufficientBalanceException("Wallet balance " + balance
                        + " is lower than the invoice amount " + amount + ". Please top up and try again");
            }

            LocalDateTime now = LocalDateTime.now();
            driverDao.deductWallet(billing.driverId(), amount);
            chargingSessionDao.updateCompleted(sessionId, now, energyKwh);
            reservationDao.updateStatus(billing.reservationId(), ReservationStatus.COMPLETED);
            int invoiceId = invoiceDao.insert(sessionId, billing.ratePerKwh(), amount, now);

            connection.commit();
            return new Invoice(invoiceId, sessionId, billing.ratePerKwh(), amount, now);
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
    public ChargingSession getSession(int sessionId) throws EVChargingException {
        return chargingSessionDao.getById(sessionId);
    }

    @Override
    public List<Invoice> getInvoicesByDriver(int driverId) throws EVChargingException {
        driverDao.getById(driverId);
        return invoiceDao.getByDriver(driverId);
    }

    @Override
    public List<Invoice> getAllInvoices() throws EVChargingException {
        return invoiceDao.getAll();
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
