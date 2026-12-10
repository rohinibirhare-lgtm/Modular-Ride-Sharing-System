package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.DriverNotFoundException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Owns driver registration, availability, and lookup only (SRP).
 */
public class DriverService {

    private final Map<String, Driver> drivers = new LinkedHashMap<>();

    public Driver registerDriver(String name, Location location, VehicleType vehicleType) {
        String id = IdGenerator.nextDriverId();
        Driver driver = new Driver(id, name, location, vehicleType);
        drivers.put(id, driver);
        return driver;
    }

    public Driver getDriverById(String driverId) {
        Driver driver = drivers.get(driverId);
        if (driver == null) {
            throw new DriverNotFoundException("No driver found with id: " + driverId);
        }
        return driver;
    }

    public void updateAvailability(String driverId, boolean available) {
        Driver driver = getDriverById(driverId);
        driver.setAvailable(available);
    }

    public List<Driver> getAvailableDrivers() {
        List<Driver> available = new ArrayList<>();
        for (Driver driver : drivers.values()) {
            if (driver.isAvailable()) {
                available.add(driver);
            }
        }
        return available;
    }

    public Collection<Driver> getAllDrivers() {
        return drivers.values();
    }
}
