package com.marketdecision.model;

public enum ShopCategory {
    PHARMACY("Pharmacy"),
    FOOD_PRODUCE("Food & Produce"),
    GRAINS_FLOUR("Grains & Flour"),
    BEVERAGES("Beverages"),
    HARDWARE("Hardware"),
    PACKAGING("Packaging"),
    PERSONAL_CARE("Personal Care"),
    OTHER("Other Wholesale");

    private final String label;

    ShopCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}