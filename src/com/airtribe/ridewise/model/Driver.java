package com.airtribe.ridewise.model;

/**
 * Represents a driver who can be matched to a {@link Ride}.
 * completedRideCount is tracked here so that {@code LeastActiveDriverStrategy}
 * can pick the driver who has done the least work so far, without the
 * strategy needing to reach into any other service (Law of Demeter).
 */
public class Driver {

    private final String id;
    private final String name;
    private Location currentLocation;
    private boolean available;
    private final VehicleType vehicleType;
    private int completedRideCount;

    public Driver(String id, String name, Location currentLocation, VehicleType vehicleType) {
        this.id = id;
        this.name = name;
        this.currentLocation = currentLocation;
        this.vehicleType = vehicleType;
        this.available = true;
        this.completedRideCount = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public int getCompletedRideCount() {
        return completedRideCount;
    }

    public void incrementCompletedRideCount() {
        this.completedRideCount++;
    }

    @Override
    public String toString() {
        return String.format(
                "Driver[id=%s, name=%s, vehicle=%s, location=%s, available=%s, completedRides=%d]",
                id, name, vehicleType, currentLocation, available, completedRideCount);
    }
}
