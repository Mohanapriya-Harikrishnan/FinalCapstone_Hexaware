package com.evcharging.dao;

import com.evcharging.entity.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/** Turns one row of a ResultSet into an entity. Kept out of the service so the SQL code stays readable. */
final class RowMapper {

    private RowMapper() {
    }

    static Station station(ResultSet rs) throws SQLException {
        return new Station(rs.getInt("station_id"), rs.getString("station_name"),
                rs.getString("city"), rs.getString("address"));
    }

    static ConnectorType connectorType(ResultSet rs) throws SQLException {
        return new ConnectorType(rs.getInt("connector_type_id"), rs.getString("type_name"));
    }

    static Charger charger(ResultSet rs) throws SQLException {
        return new Charger(rs.getInt("charger_id"), rs.getInt("station_id"), rs.getInt("connector_type_id"),
                rs.getBigDecimal("power_kw"), rs.getBigDecimal("rate_per_kwh"),
                ChargerStatus.valueOf(rs.getString("status")));
    }

    static Driver driver(ResultSet rs) throws SQLException {
        return new Driver(rs.getInt("driver_id"), rs.getString("full_name"), rs.getString("email"),
                rs.getString("phone"), rs.getBigDecimal("wallet_balance"));
    }

    static Vehicle vehicle(ResultSet rs) throws SQLException {
        return new Vehicle(rs.getInt("vehicle_id"), rs.getInt("driver_id"),
                rs.getString("registration_no"), rs.getString("model"));
    }

    static Reservation reservation(ResultSet rs) throws SQLException {
        return new Reservation(rs.getInt("reservation_id"), rs.getInt("vehicle_id"), rs.getInt("charger_id"),
                toLocal(rs.getTimestamp("start_time")), toLocal(rs.getTimestamp("end_time")),
                ReservationStatus.valueOf(rs.getString("status")));
    }

    static ChargingSession session(ResultSet rs) throws SQLException {
        return new ChargingSession(rs.getInt("session_id"), rs.getInt("reservation_id"),
                toLocal(rs.getTimestamp("start_time")), toLocal(rs.getTimestamp("end_time")),
                rs.getBigDecimal("energy_kwh"), SessionStatus.valueOf(rs.getString("status")));
    }

    static Invoice invoice(ResultSet rs) throws SQLException {
        return new Invoice(rs.getInt("invoice_id"), rs.getInt("session_id"), rs.getBigDecimal("rate_per_kwh"),
                rs.getBigDecimal("amount"), toLocal(rs.getTimestamp("issued_at")));
    }

    static ChargerSearchResult chargerSearchResult(ResultSet rs) throws SQLException {
        return new ChargerSearchResult(rs.getInt("charger_id"), rs.getString("station_name"), rs.getString("city"),
                rs.getString("type_name"), rs.getBigDecimal("power_kw"), rs.getBigDecimal("rate_per_kwh"),
                ChargerStatus.valueOf(rs.getString("status")));
    }

    // end_time of a session that is still running is NULL in the database
    private static LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
