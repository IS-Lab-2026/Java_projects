package com.kigalimarket.model;

public class PriceRecord {
    private int recordId;
    private int productId;
    private int marketId;
    private double price; // in RWF
    private String recordedDate; // Format: YYYY-MM-DD

    // Optional joined display fields for UI tables & reports
    private String productName;
    private String productUnit;
    private String marketName;
    private String marketLocation;

    public PriceRecord() {
    }

    public PriceRecord(int productId, int marketId, double price, String recordedDate) {
        this.productId = productId;
        this.marketId = marketId;
        this.price = price;
        this.recordedDate = recordedDate;
    }

    public PriceRecord(int recordId, int productId, int marketId, double price, String recordedDate) {
        this.recordId = recordId;
        this.productId = productId;
        this.marketId = marketId;
        this.price = price;
        this.recordedDate = recordedDate;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getMarketId() {
        return marketId;
    }

    public void setMarketId(int marketId) {
        this.marketId = marketId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(String recordedDate) {
        this.recordedDate = recordedDate;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductUnit() {
        return productUnit;
    }

    public void setProductUnit(String productUnit) {
        this.productUnit = productUnit;
    }

    public String getMarketName() {
        return marketName;
    }

    public void setMarketName(String marketName) {
        this.marketName = marketName;
    }

    public String getMarketLocation() {
        return marketLocation;
    }

    public void setMarketLocation(String marketLocation) {
        this.marketLocation = marketLocation;
    }
}