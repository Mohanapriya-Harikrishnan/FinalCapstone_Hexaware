package com.evcharging.dao;

import com.evcharging.entity.Invoice;
import com.evcharging.exception.EVChargingException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDao {

    private final Connection connection;

    public InvoiceDao(Connection connection) {
        this.connection = connection;
    }

    public int insert(int sessionId, BigDecimal rate, BigDecimal amount, LocalDateTime issuedAt)
            throws SQLException {
        String sql = "INSERT INTO invoice (session_id, rate_per_kwh, amount, issued_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sessionId);
            ps.setBigDecimal(2, rate);
            ps.setBigDecimal(3, amount);
            ps.setTimestamp(4, Timestamp.valueOf(issuedAt));
            ps.executeUpdate();
            return DaoSupport.generatedId(ps);
        }
    }

    public List<Invoice> getByDriver(int driverId) throws EVChargingException {
        String sql = "SELECT i.* FROM invoice i "
                + "JOIN charging_session cs ON cs.session_id = i.session_id "
                + "JOIN reservation r ON r.reservation_id = cs.reservation_id "
                + "JOIN vehicle v ON v.vehicle_id = r.vehicle_id "
                + "WHERE v.driver_id = ? ORDER BY i.issued_at DESC";
        return query(sql, driverId);
    }

    public List<Invoice> getAll() throws EVChargingException {
        return query("SELECT * FROM invoice ORDER BY invoice_id");
    }

    private List<Invoice> query(String sql, Object... params) throws EVChargingException {
        List<Invoice> invoices = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invoices.add(RowMapper.invoice(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return invoices;
    }
}
