package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.VehicleType;

/**
 * Base fare strategy: a flat base fare plus a per-kilometre rate that
 * varies by the assigned driver's vehicle type.
 */
public class DefaultFareStrategy implements FareStrategy {

    private static final double BASE_FARE = 30.0;
    private static final double DEFAULT_RATE_PER_KM = 10.0;

    @Override
    public double calculateFare(Ride ride) {
        double perKmRate = getPerKmRate(ride);
        return BASE_FARE + (ride.getDistance() * perKmRate);
    }

    private double getPerKmRate(Ride ride) {
        if (ride.getDriver() == null) {
            return DEFAULT_RATE_PER_KM;
        }
        VehicleType type = ride.getDriver().getVehicleType();
        switch (type) {
            case BIKE:
                return 6.0;
            case AUTO:
                return 9.0;
            case CAR:
                return 14.0;
            default:
                return DEFAULT_RATE_PER_KM;
        }
    }
}
