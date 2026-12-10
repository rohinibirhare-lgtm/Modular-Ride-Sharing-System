package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.exception.RideNotFoundException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Orchestrates the ride life-cycle. Depends only on the
 * {@code RideMatchingStrategy} and {@code FareStrategy} interfaces -
 * never on a concrete implementation (DIP) - and both are supplied
 * through the constructor (composition, not inheritance).
 *
 * RideService never reaches into a Driver's or Rider's collaborators;
 * it only calls methods directly on the objects it is handed
 * (Law of Demeter).
 */
public class RideService {

    private final Map<String, Ride> rides = new LinkedHashMap<>();
    private final Map<String, FareReceipt> receipts = new LinkedHashMap<>();

    private RideMatchingStrategy matchingStrategy;
    private FareStrategy fareStrategy;

    public RideService(RideMatchingStrategy matchingStrategy, FareStrategy fareStrategy) {
        this.matchingStrategy = matchingStrategy;
        this.fareStrategy = fareStrategy;
    }

    /** Allows the matching algorithm to be swapped at runtime (OCP). */
    public void setMatchingStrategy(RideMatchingStrategy matchingStrategy) {
        this.matchingStrategy = matchingStrategy;
    }

    /** Allows the pricing algorithm to be swapped at runtime (OCP). */
    public void setFareStrategy(FareStrategy fareStrategy) {
        this.fareStrategy = fareStrategy;
    }

    public Ride requestRide(Rider rider, double distance, List<Driver> availableDrivers) {
        String rideId = IdGenerator.nextRideId();
        Ride ride = new Ride(rideId, rider, distance);
        rides.put(rideId, ride);

        Driver matchedDriver = matchingStrategy.findDriver(rider, availableDrivers);
        if (matchedDriver == null) {
            ride.setStatus(RideStatus.CANCELLED);
            throw new NoDriverAvailableException(
                    "No available driver found for rider: " + rider.getName());
        }

        ride.setDriver(matchedDriver);
        ride.setStatus(RideStatus.ASSIGNED);
        matchedDriver.setAvailable(false);

        return ride;
    }

    public FareReceipt completeRide(String rideId) {
        Ride ride = getRideById(rideId);

        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Ride " + rideId + " cannot be completed from status " + ride.getStatus());
        }

        double fare = fareStrategy.calculateFare(ride);
        FareReceipt receipt = new FareReceipt(rideId, fare);
        receipts.put(rideId, receipt);

        ride.setStatus(RideStatus.COMPLETED);
        Driver driver = ride.getDriver();
        driver.setAvailable(true);
        driver.incrementCompletedRideCount();

        return receipt;
    }

    public void cancelRide(String rideId) {
        Ride ride = getRideById(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new IllegalStateException("A completed ride cannot be cancelled.");
        }
        if (ride.getDriver() != null) {
            ride.getDriver().setAvailable(true);
        }
        ride.setStatus(RideStatus.CANCELLED);
    }

    public Ride getRideById(String rideId) {
        Ride ride = rides.get(rideId);
        if (ride == null) {
            throw new RideNotFoundException("No ride found with id: " + rideId);
        }
        return ride;
    }

    public FareReceipt getReceiptForRide(String rideId) {
        return receipts.get(rideId);
    }

    public Collection<Ride> getAllRides() {
        return rides.values();
    }
}
