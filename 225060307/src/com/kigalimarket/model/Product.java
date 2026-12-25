package com.kigalimarket.model;

public class Product {
    private int productId;
    private String name;
    private String category;
    private String unit;

    public Product() {
    }

    public Product(String name, String category, String unit) {
        this.name = name;
        this.category = category;
        this.unit = unit;
    }

    public Product(int productId, String name, String category, String unit) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unit = unit;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public String toString() {
        return name + " (" + unit + ")";
    }
}