package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.List;

/**
 * Matches the rider with the available driver who has completed the
 * fewest rides so far - a simple way to balance load/earnings across
 * the driver pool.
 */
public class LeastActiveDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        Driver leastActive = null;
        int minRides = Integer.MAX_VALUE;

        for (Driver driver : drivers) {
            if (!driver.isAvailable()) {
                continue;
            }
            if (driver.getCompletedRideCount() < minRides) {
                minRides = driver.getCompletedRideCount();
                leastActive = driver;
            }
        }
        return leastActive;
    }
}
