package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.List;

/**
 * Strategy interface (ISP: a single, focused method) for selecting a
 * driver for a given rider. Implementations are interchangeable
 * (LSP) and are injected into {@code RideService} rather than being
 * hard-coded (DIP, OCP).
 */
public interface RideMatchingStrategy {
    Driver findDriver(Rider rider, List<Driver> drivers);
}
