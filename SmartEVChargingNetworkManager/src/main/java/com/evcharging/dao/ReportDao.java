package com.evcharging.dao;

import com.evcharging.entity.CityRevenue;
import com.evcharging.entity.DriverEnergy;
import com.evcharging.entity.StationUtilisation;
import com.evcharging.exception.EVChargingException;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {

    private final Connection connection;

    public ReportDao(Connection connection) {
        this.connection = connection;
    }

    public List<StationUtilisation> getStationUtilisation(LocalDate from, LocalDate to) throws EVChargingException {
        List<StationUtilisation> rows = new ArrayList<>();
        try (CallableStatement cs = connection.prepareCall("{CALL sp_station_utilisation(?, ?)}")) {
            cs.setDate(1, java.sql.Date.valueOf(from));
            cs.setDate(2, java.sql.Date.valueOf(to));
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    rows.add(new StationUtilisation(rs.getInt("station_id"), rs.getString("station_name"),
                            rs.getString("city"), rs.getInt("charger_count"), rs.getLong("booked_minutes"),
                            rs.getBigDecimal("utilisation_pct")));
                }
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return rows;
    }

    public List<CityRevenue> getRevenueByCity() throws EVChargingException {
        String sql = "SELECT city, COUNT(*) AS invoice_count, SUM(amount) AS revenue "
                + "FROM v_invoice_details GROUP BY city ORDER BY revenue DESC";
        List<CityRevenue> rows = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new CityRevenue(rs.getString("city"), rs.getInt("invoice_count"),
                        rs.getBigDecimal("revenue")));
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return rows;
    }

    public List<DriverEnergy> getDriverEnergyRanking() throws EVChargingException {
        String sql = "SELECT RANK() OVER (ORDER BY SUM(energy_kwh) DESC) AS rank_no, driver_id, driver_name, "
                + "COUNT(*) AS sessions, SUM(energy_kwh) AS total_energy "
                + "FROM v_invoice_details GROUP BY driver_id, driver_name "
                + "ORDER BY total_energy DESC, driver_id";
        List<DriverEnergy> rows = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new DriverEnergy(rs.getInt("rank_no"), rs.getInt("driver_id"),
                        rs.getString("driver_name"), rs.getInt("sessions"), rs.getBigDecimal("total_energy")));
            }
        } catch (SQLException e) {
            throw DaoSupport.translate(e, null);
        }
        return rows;
    }
}
