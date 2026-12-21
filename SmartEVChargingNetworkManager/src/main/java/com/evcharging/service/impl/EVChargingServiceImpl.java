package com.evcharging.service.impl;

import com.evcharging.dao.ChargerDao;
import com.evcharging.dao.ChargingSessionDao;
import com.evcharging.dao.DriverDao;
import com.evcharging.dao.InvoiceDao;
import com.evcharging.dao.ReportDao;
import com.evcharging.dao.ReservationDao;
import com.evcharging.dao.StationDao;
import com.evcharging.dao.VehicleDao;
import com.evcharging.entity.*;
import com.evcharging.exception.EVChargingException;
import com.evcharging.service.ChargerService;
import com.evcharging.service.ChargingSessionService;
import com.evcharging.service.DriverService;
import com.evcharging.service.IEVChargingService;
import com.evcharging.service.ReportService;
import com.evcharging.service.ReservationService;
import com.evcharging.service.StationService;
import com.evcharging.config.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class EVChargingServiceImpl implements IEVChargingService {

    private final StationService stationService;
    private final ChargerService chargerService;
    private final DriverService driverService;
    private final ReservationService reservationService;
    private final ChargingSessionService chargingSessionService;
    private final ReportService reportService;

    public EVChargingServiceImpl() throws EVChargingException {
        this(createConnection());
    }

    public EVChargingServiceImpl(Connection connection) {
        StationDao stationDao = new StationDao(connection);
        ChargerDao chargerDao = new ChargerDao(connection);
        DriverDao driverDao = new DriverDao(connection);
        VehicleDao vehicleDao = new VehicleDao(connection);
        ReservationDao reservationDao = new ReservationDao(connection);
        ChargingSessionDao chargingSessionDao = new ChargingSessionDao(connection);
        InvoiceDao invoiceDao = new InvoiceDao(connection);
        ReportDao reportDao = new ReportDao(connection);

        stationService = new StationServiceImpl(stationDao);
        chargerService = new ChargerServiceImpl(chargerDao, stationDao);
        driverService = new DriverServiceImpl(driverDao, vehicleDao);
        reservationService = new ReservationServiceImpl(connection, chargerDao, driverDao, vehicleDao, reservationDao);
        chargingSessionService = new ChargingSessionServiceImpl(connection, chargingSessionDao,
                reservationDao, chargerDao, driverDao, invoiceDao);
        reportService = new ReportServiceImpl(reportDao);
    }

    private static Connection createConnection() throws EVChargingException {
        try {
            return DBConnection.getConnection();
        } catch (SQLException e) {
            throw new EVChargingException("Could not connect to the database: " + e.getMessage(), e);
        }
    }

    @Override
    public int addStation(Station station) throws EVChargingException {
        return stationService.addStation(station);
    }

    @Override
    public void updateStation(Station station) throws EVChargingException {
        stationService.updateStation(station);
    }

    @Override
    public void removeStation(int stationId) throws EVChargingException {
        stationService.removeStation(stationId);
    }

    @Override
    public Station getStation(int stationId) throws EVChargingException {
        return stationService.getStation(stationId);
    }

    @Override
    public List<Station> getAllStations() throws EVChargingException {
        return stationService.getAllStations();
    }

    @Override
    public List<Station> searchStationsByCity(String city) throws EVChargingException {
        return stationService.searchStationsByCity(city);
    }

    @Override
    public int addCharger(Charger charger) throws EVChargingException {
        return chargerService.addCharger(charger);
    }

    @Override
    public void updateCharger(Charger charger) throws EVChargingException {
        chargerService.updateCharger(charger);
    }

    @Override
    public void removeCharger(int chargerId) throws EVChargingException {
        chargerService.removeCharger(chargerId);
    }

    @Override
    public List<Charger> getChargersByStation(int stationId) throws EVChargingException {
        return chargerService.getChargersByStation(stationId);
    }

    @Override
    public List<ConnectorType> getAllConnectorTypes() throws EVChargingException {
        return chargerService.getAllConnectorTypes();
    }

    @Override
    public List<ChargerSearchResult> searchChargers(String city, Integer connectorTypeId)
            throws EVChargingException {
        return chargerService.searchChargers(city, connectorTypeId);
    }

    @Override
    public int registerDriver(Driver driver) throws EVChargingException {
        return driverService.registerDriver(driver);
    }

    @Override
    public Driver getDriver(int driverId) throws EVChargingException {
        return driverService.getDriver(driverId);
    }

    @Override
    public void addWalletBalance(int driverId, BigDecimal amount) throws EVChargingException {
        driverService.addWalletBalance(driverId, amount);
    }

    @Override
    public int registerVehicle(Vehicle vehicle) throws EVChargingException {
        return driverService.registerVehicle(vehicle);
    }

    @Override
    public List<Vehicle> getVehiclesByDriver(int driverId) throws EVChargingException {
        return driverService.getVehiclesByDriver(driverId);
    }

    @Override
    public void addVehicleConnector(int vehicleId, int connectorTypeId) throws EVChargingException {
        driverService.addVehicleConnector(vehicleId, connectorTypeId);
    }

    @Override
    public int reserveCharger(int vehicleId, int chargerId, LocalDateTime start, LocalDateTime end)
            throws EVChargingException {
        return reservationService.reserveCharger(vehicleId, chargerId, start, end);
    }

    @Override
    public void confirmReservation(int reservationId) throws EVChargingException {
        reservationService.confirmReservation(reservationId);
    }

    @Override
    public void cancelReservation(int reservationId) throws EVChargingException {
        reservationService.cancelReservation(reservationId);
    }

    @Override
    public Reservation getReservation(int reservationId) throws EVChargingException {
        return reservationService.getReservation(reservationId);
    }

    @Override
    public List<Reservation> getReservationsByDriver(int driverId) throws EVChargingException {
        return reservationService.getReservationsByDriver(driverId);
    }

    @Override
    public int startSession(int reservationId) throws EVChargingException {
        return chargingSessionService.startSession(reservationId);
    }

    @Override
    public Invoice endSession(int sessionId, BigDecimal energyKwh) throws EVChargingException {
        return chargingSessionService.endSession(sessionId, energyKwh);
    }

    @Override
    public ChargingSession getSession(int sessionId) throws EVChargingException {
        return chargingSessionService.getSession(sessionId);
    }

    @Override
    public List<Invoice> getInvoicesByDriver(int driverId) throws EVChargingException {
        return chargingSessionService.getInvoicesByDriver(driverId);
    }

    @Override
    public List<Invoice> getAllInvoices() throws EVChargingException {
        return chargingSessionService.getAllInvoices();
    }

    @Override
    public List<StationUtilisation> getStationUtilisation(LocalDate from, LocalDate to)
            throws EVChargingException {
        return reportService.getStationUtilisation(from, to);
    }

    @Override
    public List<CityRevenue> getRevenueByCity() throws EVChargingException {
        return reportService.getRevenueByCity();
    }

    @Override
    public List<DriverEnergy> getDriverEnergyRanking() throws EVChargingException {
        return reportService.getDriverEnergyRanking();
    }
}
