package com.evcharging.dao;

import com.evcharging.exception.DuplicateRecordException;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DaoSupport {

    private static final int MYSQL_DUPLICATE_KEY = 1062;
    private static final int MYSQL_FK_PARENT_ROW = 1451;
    private static final int MYSQL_FK_CHILD_ROW = 1452;

    private DaoSupport() {
    }

    static int generatedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            keys.next();
            return keys.getInt(1);
        }
    }

    static void execute(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }

    public static EVChargingException translate(SQLException e, String duplicateMessage) {
        switch (e.getErrorCode()) {
            case MYSQL_DUPLICATE_KEY:
                return new DuplicateRecordException(
                        duplicateMessage != null ? duplicateMessage : "That record already exists");
            case MYSQL_FK_CHILD_ROW:
                return new RecordNotFoundException(
                        "A record you referred to (station, driver, vehicle, connector...) does not exist");
            case MYSQL_FK_PARENT_ROW:
                return new EVChargingException("Other records still depend on this one, so it cannot be deleted", e);
            default:
                return new EVChargingException("Database error: " + e.getMessage(), e);
        }
    }

    static EVChargingException translateDelete(SQLException e, String inUseMessage) {
        if (e.getErrorCode() == MYSQL_FK_PARENT_ROW) {
            return new EVChargingException(inUseMessage, e);
        }
        return translate(e, null);
    }
}
