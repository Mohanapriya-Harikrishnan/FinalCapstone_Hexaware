package com.evcharging.service.impl;

import com.evcharging.dao.ChargerDao;
import com.evcharging.dao.StationDao;
import com.evcharging.entity.Charger;
import com.evcharging.entity.ChargerSearchResult;
import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.ConnectorType;
import com.evcharging.exception.EVChargingException;
import com.evcharging.exception.InvalidInputException;
import com.evcharging.service.ChargerService;
import com.evcharging.util.Validator;

import java.util.List;

public class ChargerServiceImpl implements ChargerService {

    private final ChargerDao chargerDao;
    private final StationDao stationDao;

    public ChargerServiceImpl(ChargerDao chargerDao, StationDao stationDao) {
        this.chargerDao = chargerDao;
        this.stationDao = stationDao;
    }

    @Override
    public int addCharger(Charger charger) throws EVChargingException {
        Validator.requirePositive("Power (kW)", charger.getPowerKw());
        Validator.requirePositive("Rate per kWh", charger.getRatePerKwh());
        ChargerStatus status = charger.getStatus() == null ? ChargerStatus.AVAILABLE : charger.getStatus();
        return chargerDao.insert(charger, status);
    }

    @Override
    public void updateCharger(Charger charger) throws EVChargingException {
        Validator.requirePositive("Power (kW)", charger.getPowerKw());
        Validator.requirePositive("Rate per kWh", charger.getRatePerKwh());
        if (charger.getStatus() == null) {
            throw new InvalidInputException("Charger status is required");
        }
        chargerDao.update(charger);
    }

    @Override
    public void removeCharger(int chargerId) throws EVChargingException {
        chargerDao.delete(chargerId);
    }

    @Override
    public List<Charger> getChargersByStation(int stationId) throws EVChargingException {
        stationDao.getById(stationId);
        return chargerDao.getByStation(stationId);
    }

    @Override
    public List<ConnectorType> getAllConnectorTypes() throws EVChargingException {
        return chargerDao.getAllConnectorTypes();
    }

    @Override
    public List<ChargerSearchResult> searchChargers(String city, Integer connectorTypeId)
            throws EVChargingException {
        Validator.requireText("City", city);
        return chargerDao.search(city, connectorTypeId);
    }
}
