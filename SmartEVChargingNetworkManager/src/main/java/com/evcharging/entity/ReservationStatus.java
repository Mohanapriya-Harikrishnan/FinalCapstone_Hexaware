package com.evcharging.entity;

/** Lifecycle: REQUESTED -> CONFIRMED -> COMPLETED, or CANCELLED before charging starts. */
public enum ReservationStatus {
    REQUESTED, CONFIRMED, COMPLETED, CANCELLED
}
