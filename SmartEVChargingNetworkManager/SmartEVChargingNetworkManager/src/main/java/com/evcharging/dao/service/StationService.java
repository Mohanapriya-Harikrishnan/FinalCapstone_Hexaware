package com.evcharging.dao.service;

import com.evcharging.entity.Station;
import com.evcharging.exception.EVChargingException;

import java.util.List;

public interface StationService {
    int addStation(Station station) throws EVChargingException;

    void updateStation(Station station) throws EVChargingException;

    void removeStation(int stationId) throws EVChargingException;

    Station getStation(int stationId) throws EVChargingException;

    List<Station> getAllStations() throws EVChargingException;

    List<Station> searchStationsByCity(String city) throws EVChargingException;
}
