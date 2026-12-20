package com.evcharging.service.impl;

import com.evcharging.dao.StationDao;
import com.evcharging.entity.Station;
import com.evcharging.exception.EVChargingException;
import com.evcharging.service.StationService;
import com.evcharging.util.Validator;

import java.util.List;

public class StationServiceImpl implements StationService {

    private final StationDao stationDao;

    public StationServiceImpl(StationDao stationDao) {
        this.stationDao = stationDao;
    }

    @Override
    public int addStation(Station station) throws EVChargingException {
        Validator.requireText("Station name", station.getStationName());
        Validator.requireText("City", station.getCity());
        return stationDao.insert(station);
    }

    @Override
    public void updateStation(Station station) throws EVChargingException {
        Validator.requireText("Station name", station.getStationName());
        Validator.requireText("City", station.getCity());
        stationDao.update(station);
    }

    @Override
    public void removeStation(int stationId) throws EVChargingException {
        stationDao.delete(stationId);
    }

    @Override
    public Station getStation(int stationId) throws EVChargingException {
        return stationDao.getById(stationId);
    }

    @Override
    public List<Station> getAllStations() throws EVChargingException {
        return stationDao.getAll();
    }

    @Override
    public List<Station> searchStationsByCity(String city) throws EVChargingException {
        Validator.requireText("City", city);
        return stationDao.searchByCity(city);
    }
}
