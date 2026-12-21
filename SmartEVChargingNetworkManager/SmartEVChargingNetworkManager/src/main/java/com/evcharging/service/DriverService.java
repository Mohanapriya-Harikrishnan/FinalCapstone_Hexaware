package com.evcharging.service;

import com.evcharging.entity.Driver;
import com.evcharging.entity.Vehicle;
import com.evcharging.exception.EVChargingException;

import java.math.BigDecimal;
import java.util.List;

public interface DriverService {
    int registerDriver(Driver driver) throws EVChargingException;

    Driver getDriver(int driverId) throws EVChargingException;

    void addWalletBalance(int driverId, BigDecimal amount) throws EVChargingException;

    int registerVehicle(Vehicle vehicle) throws EVChargingException;

    List<Vehicle> getVehiclesByDriver(int driverId) throws EVChargingException;

    void addVehicleConnector(int vehicleId, int connectorTypeId) throws EVChargingException;
}
