package com.evcharging.dao;

import com.evcharging.exception.EVChargingException;

/**
 * Legacy constructor and type bridge for callers using the original dao package.
 */
public class EVChargingServiceImpl extends com.evcharging.service.impl.EVChargingServiceImpl
        implements IEVChargingService {

    public EVChargingServiceImpl() throws EVChargingException {
        super();
    }
}
