package com.airtribe.ridewise.model;

/**
 * Represents a person who books rides. Riders are intentionally kept
 * free of any business logic (anaemic-by-design domain object) - all
 * behaviour lives in the service layer (SRP).
 */
public class Rider {

    private final String id;
    private final String name;
    private Location location;

    public Rider(String id, String name, Location location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return String.format("Rider[id=%s, name=%s, location=%s]", id, name, location);
    }
}
