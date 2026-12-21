package com.evcharging.dao;

import com.evcharging.entity.Station;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StationDao {

    private final Connection connection;

    public StationDao(Connection connection) {
        this.connection = connection;
    }

    public int insert(Station station) throws EVChargingException {
        String sql = "INSERT INTO station (station_name, city, address) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, station.getStationName().trim());
            ps.setString(2, station.getCity().trim());
            ps.setString(3, station.getAddress());
            ps.executeUpdate();
            int id = DaoSupport.generatedId(ps);
            station.setStationId(id);
            return id;
        } catch (SQLException e) {
            throw DaoSupport.translate(e, "A station with this name already exists in that city");
        }
    }

    public void update(Station station) throws EVChargingException {
        String sql = "UPDATE station SET station_name = ?, city = ?, address = ? WHERE station_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, station.getStationName().trim());
            ps.setString(2, station.getCity().trim());
            ps.setString(3, station.getAddress());
            ps.setInt(4, station.getStationId());
            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Station " + station.getStationId() + " not found");
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, "A station with this name already exists in that city");
        }
    }

    public void delete(int stationId) throws EVChargingException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM station WHERE station_id = ?")) {
            ps.setInt(1, stationId);
            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Station " + stationId + " not found");
            }
        } catch (SQLException e) {
            throw DaoSupport.translateDelete(e, "This station still has chargers. Remove its chargers first");
        }
    }

    public Station getById(int stationId) throws EVChargingException {
        String sql = "SELECT * FROM station WHERE station_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, stationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return RowMapper.station(rs);
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        throw new RecordNotFoundException("Station " + stationId + " not found");
    }

    public List<Station> getAll() throws EVChargingException {
        List<Station> stations = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM station ORDER BY station_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stations.add(RowMapper.station(rs));
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return stations;
    }

    public List<Station> searchByCity(String city) throws EVChargingException {
        List<Station> stations = new ArrayList<>();
        String sql = "SELECT * FROM station WHERE city LIKE ? ORDER BY station_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + city.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stations.add(RowMapper.station(rs));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return stations;
    }
}
