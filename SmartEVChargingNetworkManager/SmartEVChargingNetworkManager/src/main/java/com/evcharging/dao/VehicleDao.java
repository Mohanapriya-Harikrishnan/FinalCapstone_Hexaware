package com.evcharging.dao;

import com.evcharging.entity.Vehicle;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VehicleDao {

    private final Connection connection;

    public VehicleDao(Connection connection) {
        this.connection = connection;
    }

    public int insert(Vehicle vehicle) throws EVChargingException {
        String sql = "INSERT INTO vehicle (driver_id, registration_no, model) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, vehicle.getDriverId());
            ps.setString(2, vehicle.getRegistrationNo().trim().toUpperCase());
            ps.setString(3, vehicle.getModel().trim());
            ps.executeUpdate();
            int id = DaoSupport.generatedId(ps);
            vehicle.setVehicleId(id);
            return id;
        } catch (SQLException e) {
            throw DaoSupport.translate(e, "A vehicle with this registration number already exists");
        }
    }

    public List<Vehicle> getByDriver(int driverId) throws EVChargingException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicle WHERE driver_id = ? ORDER BY vehicle_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(RowMapper.vehicle(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return vehicles;
    }

    public void addConnector(int vehicleId, int connectorTypeId) throws EVChargingException {
        String sql = "INSERT INTO vehicle_connector (vehicle_id, connector_type_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setInt(2, connectorTypeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DaoSupport.translate(e, "This vehicle already has that connector type");
        }
    }

    public void requireExists(int vehicleId) throws SQLException, EVChargingException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM vehicle WHERE vehicle_id = ?")) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RecordNotFoundException("Vehicle " + vehicleId + " not found");
                }
            }
        }
    }

    public boolean supportsConnector(int vehicleId, int connectorTypeId) throws SQLException {
        String sql = "SELECT 1 FROM vehicle_connector WHERE vehicle_id = ? AND connector_type_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setInt(2, connectorTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
