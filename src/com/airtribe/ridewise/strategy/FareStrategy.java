package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Strategy interface for fare calculation. Kept separate from
 * {@code RideMatchingStrategy} (ISP) so a class never has to depend on
 * pricing logic just to do matching, or vice versa.
 */
public interface FareStrategy {
    double calculateFare(Ride ride);
}
