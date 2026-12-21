package com.evcharging.service.impl;

import com.evcharging.dao.DriverDao;
import com.evcharging.dao.VehicleDao;
import com.evcharging.entity.Driver;
import com.evcharging.entity.Vehicle;
import com.evcharging.exception.EVChargingException;
import com.evcharging.service.DriverService;
import com.evcharging.util.Validator;

import java.math.BigDecimal;
import java.util.List;

public class DriverServiceImpl implements DriverService {

    private final DriverDao driverDao;
    private final VehicleDao vehicleDao;

    public DriverServiceImpl(DriverDao driverDao, VehicleDao vehicleDao) {
        this.driverDao = driverDao;
        this.vehicleDao = vehicleDao;
    }

    @Override
    public int registerDriver(Driver driver) throws EVChargingException {
        Validator.requireText("Name", driver.getFullName());
        Validator.requireEmail(driver.getEmail());
        Validator.requirePhone(driver.getPhone());
        BigDecimal opening = driver.getWalletBalance() == null ? BigDecimal.ZERO : driver.getWalletBalance();
        Validator.requireNotNegative("Opening balance", opening);
        return driverDao.insert(driver, opening);
    }

    @Override
    public Driver getDriver(int driverId) throws EVChargingException {
        return driverDao.getById(driverId);
    }

    @Override
    public void addWalletBalance(int driverId, BigDecimal amount) throws EVChargingException {
        Validator.requirePositive("Top-up amount", amount);
        driverDao.addWalletBalance(driverId, amount);
    }

    @Override
    public int registerVehicle(Vehicle vehicle) throws EVChargingException {
        Validator.requireText("Registration number", vehicle.getRegistrationNo());
        Validator.requireText("Model", vehicle.getModel());
        return vehicleDao.insert(vehicle);
    }

    @Override
    public List<Vehicle> getVehiclesByDriver(int driverId) throws EVChargingException {
        driverDao.getById(driverId);
        return vehicleDao.getByDriver(driverId);
    }

    @Override
    public void addVehicleConnector(int vehicleId, int connectorTypeId) throws EVChargingException {
        vehicleDao.addConnector(vehicleId, connectorTypeId);
    }
}
