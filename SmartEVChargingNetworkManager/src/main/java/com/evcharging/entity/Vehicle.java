package com.evcharging.entity;

public class Vehicle {

    private int vehicleId;
    private int driverId;
    private String registrationNo;
    private String model;

    public Vehicle() {
    }

    public Vehicle(int vehicleId, int driverId, String registrationNo, String model) {
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.registrationNo = registrationNo;
        this.model = model;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + vehicleId + ", reg=" + registrationNo + ", model=" + model + "}";
    }
}
