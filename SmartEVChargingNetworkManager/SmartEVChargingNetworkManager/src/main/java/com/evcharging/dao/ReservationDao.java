package com.evcharging.dao;

import com.evcharging.entity.Reservation;
import com.evcharging.entity.ReservationStatus;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationDao {

    private final Connection connection;

    public ReservationDao(Connection connection) {
        this.connection = connection;
    }

    public boolean hasOverlap(int chargerId, LocalDateTime start, LocalDateTime end) throws SQLException {
        String sql = "SELECT 1 FROM reservation WHERE charger_id = ? "
                + "AND status IN ('REQUESTED', 'CONFIRMED') AND start_time < ? AND end_time > ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, chargerId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(int vehicleId, int chargerId, LocalDateTime start, LocalDateTime end) throws SQLException {
        String sql = "INSERT INTO reservation (vehicle_id, charger_id, start_time, end_time, status) "
                + "VALUES (?, ?, ?, ?, 'REQUESTED')";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, vehicleId);
            ps.setInt(2, chargerId);
            ps.setTimestamp(3, Timestamp.valueOf(start));
            ps.setTimestamp(4, Timestamp.valueOf(end));
            ps.executeUpdate();
            return DaoSupport.generatedId(ps);
        }
    }

    public void updateStatus(int reservationId, ReservationStatus status) throws EVChargingException {
        try {
            DaoSupport.execute(connection, "UPDATE reservation SET status = ? WHERE reservation_id = ?",
                    status.name(), reservationId);
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
    }

    public Reservation getById(int reservationId) throws EVChargingException {
        String sql = "SELECT * FROM reservation WHERE reservation_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return RowMapper.reservation(rs);
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        throw new RecordNotFoundException("Reservation " + reservationId + " not found");
    }

    public List<Reservation> getByDriver(int driverId) throws EVChargingException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT r.* FROM reservation r JOIN vehicle v ON v.vehicle_id = r.vehicle_id "
                + "WHERE v.driver_id = ? ORDER BY r.start_time DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(RowMapper.reservation(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return list;
    }

    public boolean sessionExists(int reservationId) throws EVChargingException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM charging_session WHERE reservation_id = ?")) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
    }
}
