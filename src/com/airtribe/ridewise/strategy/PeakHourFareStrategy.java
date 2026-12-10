package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

import java.time.LocalTime;

/**
 * Decorates another {@link FareStrategy} (composition, not inheritance)
 * and applies a surge multiplier when the current time falls inside a
 * configured peak window. Because it depends only on the FareStrategy
 * interface, it can wrap DefaultFareStrategy or any future strategy
 * without modification (OCP).
 */
public class PeakHourFareStrategy implements FareStrategy {

    private final FareStrategy baseStrategy;
    private final double peakMultiplier;
    private final LocalTime peakStart;
    private final LocalTime peakEnd;

    public PeakHourFareStrategy(FareStrategy baseStrategy, double peakMultiplier,
                                 LocalTime peakStart, LocalTime peakEnd) {
        this.baseStrategy = baseStrategy;
        this.peakMultiplier = peakMultiplier;
        this.peakStart = peakStart;
        this.peakEnd = peakEnd;
    }

    /**
     * Convenience constructor with sensible defaults: 1.5x surge during
     * the 08:00-11:00 morning peak window.
     */
    public PeakHourFareStrategy(FareStrategy baseStrategy) {
        this(baseStrategy, 1.5, LocalTime.of(8, 0), LocalTime.of(11, 0));
    }

    @Override
    public double calculateFare(Ride ride) {
        double baseFare = baseStrategy.calculateFare(ride);
        return isPeakHour() ? baseFare * peakMultiplier : baseFare;
    }

    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        return !now.isBefore(peakStart) && !now.isAfter(peakEnd);
    }
}
