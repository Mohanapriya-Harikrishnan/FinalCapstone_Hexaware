package com.evcharging.dao;

import com.evcharging.entity.Driver;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DriverDao {

    private final Connection connection;

    public DriverDao(Connection connection) {
        this.connection = connection;
    }

    public int insert(Driver driver, BigDecimal openingBalance) throws EVChargingException {
        String sql = "INSERT INTO driver (full_name, email, phone, wallet_balance) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, driver.getFullName().trim());
            ps.setString(2, driver.getEmail().trim());
            ps.setString(3, driver.getPhone());
            ps.setBigDecimal(4, openingBalance);
            ps.executeUpdate();
            int id = DaoSupport.generatedId(ps);
            driver.setDriverId(id);
            return id;
        } catch (SQLException e) {
            throw DaoSupport.translate(e, "A driver with this email is already registered");
        }
    }

    public Driver getById(int driverId) throws EVChargingException {
        String sql = "SELECT * FROM driver WHERE driver_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return RowMapper.driver(rs);
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        throw new RecordNotFoundException("Driver " + driverId + " not found");
    }

    public void addWalletBalance(int driverId, BigDecimal amount) throws EVChargingException {
        String sql = "UPDATE driver SET wallet_balance = wallet_balance + ? WHERE driver_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, driverId);
            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Driver " + driverId + " not found");
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
    }

    public BigDecimal readWalletForUpdate(int driverId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT wallet_balance FROM driver WHERE driver_id = ? FOR UPDATE")) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    public void deductWallet(int driverId, BigDecimal amount) throws SQLException {
        DaoSupport.execute(connection, "UPDATE driver SET wallet_balance = wallet_balance - ? WHERE driver_id = ?",
                amount, driverId);
    }
}
