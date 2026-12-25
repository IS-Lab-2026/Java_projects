package com.marketdecision.model;

public record Zone(String id, String name, String district, double lat, double lng) {
    @Override
    public String toString() {
        return name + " (" + district + ")";
    }
}