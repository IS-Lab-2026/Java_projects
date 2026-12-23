package com.onlineticketing.model;

public class RouteOption {
    private final int routeId;
    private final String destination;
    private final double fareRwf;
    private final String duration;

    public RouteOption(int routeId, String destination, double fareRwf, String duration) {
        this.routeId = routeId;
        this.destination = destination;
        this.fareRwf = fareRwf;
        this.duration = duration;
    }

    public int getRouteId() { return routeId; }
    public String getDestination() { return destination; }
    public double getFareRwf() { return fareRwf; }
    public String getDuration() { return duration; }

    @Override
    public String toString() {
        return String.format("Nyabugogo -> %s (%,.0f RWF | %s)", destination, fareRwf, duration);
    }
}