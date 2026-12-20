package com.evcharging.service;

import com.evcharging.entity.Charger;
import com.evcharging.entity.ChargerSearchResult;
import com.evcharging.entity.ConnectorType;
import com.evcharging.exception.EVChargingException;

import java.util.List;

public interface ChargerService {
    int addCharger(Charger charger) throws EVChargingException;

    void updateCharger(Charger charger) throws EVChargingException;

    void removeCharger(int chargerId) throws EVChargingException;

    List<Charger> getChargersByStation(int stationId) throws EVChargingException;

    List<ConnectorType> getAllConnectorTypes() throws EVChargingException;

    List<ChargerSearchResult> searchChargers(String city, Integer connectorTypeId) throws EVChargingException;
}
