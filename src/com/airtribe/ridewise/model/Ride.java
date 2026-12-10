package com.airtribe.ridewise.model;

import java.time.LocalDateTime;

/**
 * Represents a single ride. Holds an association to {@link Rider} and
 * {@link Driver}, and owns its current {@link RideStatus}.
 */
public class Ride {

    private final String id;
    private final Rider rider;
    private Driver driver;
    private final double distance;
    private RideStatus status;
    private final LocalDateTime requestedAt;

    public Ride(String id, Rider rider, double distance) {
        this.id = id;
        this.rider = rider;
        this.distance = distance;
        this.status = RideStatus.REQUESTED;
        this.requestedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public double getDistance() {
        return distance;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    @Override
    public String toString() {
        String driverName = (driver == null) ? "UNASSIGNED" : driver.getName();
        return String.format("Ride[id=%s, rider=%s, driver=%s, distance=%.2fkm, status=%s]",
                id, rider.getName(), driverName, distance, status);
    }
}
