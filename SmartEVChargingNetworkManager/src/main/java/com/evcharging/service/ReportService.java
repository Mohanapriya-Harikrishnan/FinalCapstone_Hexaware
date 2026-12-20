package com.evcharging.service;

import com.evcharging.entity.CityRevenue;
import com.evcharging.entity.DriverEnergy;
import com.evcharging.entity.StationUtilisation;
import com.evcharging.exception.EVChargingException;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    List<StationUtilisation> getStationUtilisation(LocalDate from, LocalDate to) throws EVChargingException;

    List<CityRevenue> getRevenueByCity() throws EVChargingException;

    List<DriverEnergy> getDriverEnergyRanking() throws EVChargingException;
}
