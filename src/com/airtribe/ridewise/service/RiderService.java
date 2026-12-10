package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.RiderNotFoundException;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Owns rider registration and lookup only (SRP). Nothing in this class
 * knows about rides, drivers, or fares.
 */
public class RiderService {

    private final Map<String, Rider> riders = new LinkedHashMap<>();

    public Rider registerRider(String name, Location location) {
        String id = IdGenerator.nextRiderId();
        Rider rider = new Rider(id, name, location);
        riders.put(id, rider);
        return rider;
    }

    public Rider getRiderById(String riderId) {
        Rider rider = riders.get(riderId);
        if (rider == null) {
            throw new RiderNotFoundException("No rider found with id: " + riderId);
        }
        return rider;
    }

    public Collection<Rider> getAllRiders() {
        return riders.values();
    }
}
