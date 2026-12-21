package com.evcharging.dao;

import com.evcharging.entity.Charger;
import com.evcharging.entity.ChargerSearchResult;
import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.ConnectorType;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ChargerDao {

    private final Connection connection;

    public ChargerDao(Connection connection) {
        this.connection = connection;
    }

    public int insert(Charger charger, ChargerStatus status) throws EVChargingException {
        String sql = "INSERT INTO charger (station_id, connector_type_id, power_kw, rate_per_kwh, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, charger.getStationId());
            ps.setInt(2, charger.getConnectorTypeId());
            ps.setBigDecimal(3, charger.getPowerKw());
            ps.setBigDecimal(4, charger.getRatePerKwh());
            ps.setString(5, status.name());
            ps.executeUpdate();
            int id = DaoSupport.generatedId(ps);
            charger.setChargerId(id);
            return id;
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
    }

    public void update(Charger charger) throws EVChargingException {
        String sql = "UPDATE charger SET power_kw = ?, rate_per_kwh = ?, status = ? WHERE charger_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBigDecimal(1, charger.getPowerKw());
            ps.setBigDecimal(2, charger.getRatePerKwh());
            ps.setString(3, charger.getStatus().name());
            ps.setInt(4, charger.getChargerId());
            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Charger " + charger.getChargerId() + " not found");
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
    }

    public void delete(int chargerId) throws EVChargingException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM charger WHERE charger_id = ?")) {
            ps.setInt(1, chargerId);
            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Charger " + chargerId + " not found");
            }
        } catch (SQLException e) {
            throw DaoSupport.translateDelete(e,
                    "This charger has reservations and cannot be deleted. Set it to MAINTENANCE instead");
        }
    }

    public List<Charger> getByStation(int stationId) throws EVChargingException {
        List<Charger> chargers = new ArrayList<>();
        String sql = "SELECT * FROM charger WHERE station_id = ? ORDER BY charger_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, stationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    chargers.add(RowMapper.charger(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return chargers;
    }

    public List<ConnectorType> getAllConnectorTypes() throws EVChargingException {
        List<ConnectorType> types = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM connector_type ORDER BY connector_type_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                types.add(RowMapper.connectorType(rs));
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return types;
    }

    public List<ChargerSearchResult> search(String city, Integer connectorTypeId) throws EVChargingException {
        StringBuilder sql = new StringBuilder(
                "SELECT c.charger_id, s.station_name, s.city, ct.type_name, c.power_kw, c.rate_per_kwh, c.status "
                        + "FROM charger c "
                        + "JOIN station s ON s.station_id = c.station_id "
                        + "JOIN connector_type ct ON ct.connector_type_id = c.connector_type_id "
                        + "WHERE s.city LIKE ?");
        if (connectorTypeId != null) {
            sql.append(" AND c.connector_type_id = ?");
        }
        sql.append(" ORDER BY c.rate_per_kwh, c.charger_id");

        List<ChargerSearchResult> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + city.trim() + "%");
            if (connectorTypeId != null) {
                ps.setInt(2, connectorTypeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(RowMapper.chargerSearchResult(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return results;
    }

    public ChargerStatus lockStatus(int chargerId) throws SQLException, EVChargingException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT status FROM charger WHERE charger_id = ? FOR UPDATE")) {
            ps.setInt(1, chargerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RecordNotFoundException("Charger " + chargerId + " not found");
                }
                return ChargerStatus.valueOf(rs.getString("status"));
            }
        }
    }

    public ChargerStatus getStatus(int chargerId) throws EVChargingException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT status FROM charger WHERE charger_id = ?")) {
            ps.setInt(1, chargerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RecordNotFoundException("Charger " + chargerId + " not found");
                }
                return ChargerStatus.valueOf(rs.getString("status"));
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
    }

    public int getConnectorTypeId(int chargerId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT connector_type_id FROM charger WHERE charger_id = ?")) {
            ps.setInt(1, chargerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
