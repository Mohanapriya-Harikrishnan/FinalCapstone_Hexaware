package com.evcharging.dao;

import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.SessionStatus;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ChargingSessionDao {

    public record BillingData(SessionStatus status, int reservationId, BigDecimal ratePerKwh, int driverId) {
    }

    private final Connection connection;

    public ChargingSessionDao(Connection connection) {
        this.connection = connection;
    }

    public int insert(int reservationId, LocalDateTime startTime) throws EVChargingException {
        String sql = "INSERT INTO charging_session (reservation_id, start_time, status) "
                + "VALUES (?, ?, 'IN_PROGRESS')";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reservationId);
            ps.setTimestamp(2, Timestamp.valueOf(startTime));
            ps.executeUpdate();
            return DaoSupport.generatedId(ps);
        } catch (SQLException e) {
            throw DaoSupport.translate(e, "A session already exists for this reservation");
        }
    }

    public ChargingSession getById(int sessionId) throws EVChargingException {
        String sql = "SELECT * FROM charging_session WHERE session_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return RowMapper.session(rs);
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        throw new RecordNotFoundException("Session " + sessionId + " not found");
    }

    public BillingData getBillingDataForUpdate(int sessionId) throws SQLException, EVChargingException {
        String sql = "SELECT cs.status, cs.reservation_id, c.rate_per_kwh, v.driver_id "
                + "FROM charging_session cs "
                + "JOIN reservation r ON r.reservation_id = cs.reservation_id "
                + "JOIN vehicle v ON v.vehicle_id = r.vehicle_id "
                + "JOIN charger c ON c.charger_id = r.charger_id "
                + "WHERE cs.session_id = ? FOR UPDATE";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RecordNotFoundException("Session " + sessionId + " not found");
                }
                return new BillingData(SessionStatus.valueOf(rs.getString("status")),
                        rs.getInt("reservation_id"), rs.getBigDecimal("rate_per_kwh"),
                        rs.getInt("driver_id"));
            }
        }
    }

    public void updateCompleted(int sessionId, LocalDateTime endTime, BigDecimal energyKwh) throws SQLException {
        DaoSupport.execute(connection, "UPDATE charging_session SET end_time = ?, energy_kwh = ?, status = 'COMPLETED' "
                        + "WHERE session_id = ?",
                Timestamp.valueOf(endTime), energyKwh, sessionId);
    }

    public boolean existsForReservation(int reservationId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM charging_session WHERE reservation_id = ?")) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
