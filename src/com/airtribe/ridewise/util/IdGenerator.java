package com.airtribe.ridewise.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Centralised, thread-safe ID generation so that ID-formatting logic
 * lives in exactly one place (DRY) instead of being duplicated across
 * the three services.
 */
public final class IdGenerator {

    private static final AtomicInteger RIDER_COUNTER = new AtomicInteger(0);
    private static final AtomicInteger DRIVER_COUNTER = new AtomicInteger(0);
    private static final AtomicInteger RIDE_COUNTER = new AtomicInteger(0);

    private IdGenerator() {
        // utility class, no instances
    }

    public static String nextRiderId() {
        return "R-" + RIDER_COUNTER.incrementAndGet();
    }

    public static String nextDriverId() {
        return "D-" + DRIVER_COUNTER.incrementAndGet();
    }

    public static String nextRideId() {
        return "RIDE-" + RIDE_COUNTER.incrementAndGet();
    }
}
