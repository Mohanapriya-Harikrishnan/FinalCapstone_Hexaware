package com.evcharging.service;

import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.Invoice;
import com.evcharging.exception.EVChargingException;

import java.math.BigDecimal;
import java.util.List;

public interface ChargingSessionService {
    int startSession(int reservationId) throws EVChargingException;

    Invoice endSession(int sessionId, BigDecimal energyKwh) throws EVChargingException;

    ChargingSession getSession(int sessionId) throws EVChargingException;

    List<Invoice> getInvoicesByDriver(int driverId) throws EVChargingException;

    List<Invoice> getAllInvoices() throws EVChargingException;
}
