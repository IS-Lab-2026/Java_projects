package com.marketdecision.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Market {
    private final String id;
    private final String name;
    private final String location;
    private final double distanceKm;
    private final BigDecimal transportCost;

    public Market(String id, String name, String location, double distanceKm, BigDecimal transportCost) {
        this.id = requireNonBlank(id, "Market ID");
        this.name = requireNonBlank(name, "Market name");
        this.location = requireNonBlank(location, "Location");
        if (distanceKm < 0 || Double.isNaN(distanceKm) || Double.isInfinite(distanceKm)) {
            throw new IllegalArgumentException("Distance must be a non-negative finite number");
        }
        this.distanceKm = distanceKm;
        this.transportCost = Objects.requireNonNull(transportCost, "Transport cost must not be null");
        if (this.transportCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Transport cost must not be negative");
        }
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public double getDistanceKm() { return distanceKm; }
    public BigDecimal getTransportCost() { return transportCost; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Market other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}