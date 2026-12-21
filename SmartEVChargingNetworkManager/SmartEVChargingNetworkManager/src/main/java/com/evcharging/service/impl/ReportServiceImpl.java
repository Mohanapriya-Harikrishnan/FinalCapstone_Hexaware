package com.evcharging.service.impl;

import com.evcharging.dao.ReportDao;
import com.evcharging.entity.CityRevenue;
import com.evcharging.entity.DriverEnergy;
import com.evcharging.entity.StationUtilisation;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.InvalidInputException;
import com.evcharging.service.ReportService;

import java.time.LocalDate;
import java.util.List;

public class ReportServiceImpl implements ReportService {

    private final ReportDao reportDao;

    public ReportServiceImpl(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    @Override
    public List<StationUtilisation> getStationUtilisation(LocalDate from, LocalDate to) throws EVChargingException {
        if (from == null || to == null || to.isBefore(from)) {
            throw new InvalidInputException("Give a valid date range (the end date cannot be before the start date)");
        }
        return reportDao.getStationUtilisation(from, to);
    }

    @Override
    public List<CityRevenue> getRevenueByCity() throws EVChargingException {
        return reportDao.getRevenueByCity();
    }

    @Override
    public List<DriverEnergy> getDriverEnergyRanking() throws EVChargingException {
        return reportDao.getDriverEnergyRanking();
    }
}
