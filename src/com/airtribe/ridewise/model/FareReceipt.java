package com.airtribe.ridewise.model;

import java.time.LocalDateTime;

/**
 * A FareReceipt is owned exclusively by the {@link Ride} it was generated
 * for (Composition: Ride -> FareReceipt). It cannot meaningfully exist
 * without a completed ride.
 */
public class FareReceipt {

    private final String rideId;
    private final double amount;
    private final LocalDateTime generatedAt;

    public FareReceipt(String rideId, double amount) {
        this.rideId = rideId;
        this.amount = amount;
        this.generatedAt = LocalDateTime.now();
    }

    public String getRideId() {
        return rideId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public String toString() {
        return String.format("FareReceipt[rideId=%s, amount=Rs.%.2f, generatedAt=%s]",
                rideId, amount, generatedAt);
    }
}
