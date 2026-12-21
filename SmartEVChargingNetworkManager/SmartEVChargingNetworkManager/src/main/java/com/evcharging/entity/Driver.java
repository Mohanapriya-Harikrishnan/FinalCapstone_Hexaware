package com.evcharging.entity;

import java.math.BigDecimal;

public class Driver {

    private int driverId;
    private String fullName;
    private String email;
    private String phone;
    private BigDecimal walletBalance;

    public Driver() {
    }

    public Driver(int driverId, String fullName, String email, String phone, BigDecimal walletBalance) {
        this.driverId = driverId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.walletBalance = walletBalance;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public BigDecimal getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(BigDecimal walletBalance) {
        this.walletBalance = walletBalance;
    }

    @Override
    public String toString() {
        return "Driver{id=" + driverId + ", name=" + fullName + ", wallet=" + walletBalance + "}";
    }
}
