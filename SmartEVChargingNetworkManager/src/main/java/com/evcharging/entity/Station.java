package com.evcharging.entity;

public class Station {

    private int stationId;
    private String stationName;
    private String city;
    private String address;

    public Station() {
    }

    public Station(int stationId, String stationName, String city, String address) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.city = city;
        this.address = address;
    }

    public int getStationId() {
        return stationId;
    }

    public void setStationId(int stationId) {
        this.stationId = stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Station{id=" + stationId + ", name=" + stationName + ", city=" + city + "}";
    }
}
