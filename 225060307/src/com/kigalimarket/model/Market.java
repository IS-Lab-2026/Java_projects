package com.kigalimarket.model;

public class Market {
    private int marketId;
    private String name;
    private String location;

    public Market() {
    }

    public Market(String name, String location) {
        this.name = name;
        this.location = location;
    }

    public Market(int marketId, String name, String location) {
        this.marketId = marketId;
        this.name = name;
        this.location = location;
    }

    public int getMarketId() {
        return marketId;
    }

    public void setMarketId(int marketId) {
        this.marketId = marketId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return name + " - " + location;
    }
}
