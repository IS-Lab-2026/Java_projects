package com.mycompany.corpstock;

public class Product {
    private final String firmId;
    private final String sku;
    private String name;
    private String category;
    private double unitPrice;
    private int quantity;
    private int reorderLimit;

    public Product(String firmId, String sku, String name, String category,
                   double unitPrice, int quantity, int reorderLimit) {
        this.firmId = firmId;
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.reorderLimit = reorderLimit;
    }

    public String getFirmId() { return firmId; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getReorderLimit() { return reorderLimit; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setReorderLimit(int reorderLimit) { this.reorderLimit = reorderLimit; }

    public double getTotalValue() {
        return unitPrice * quantity;
    }

    public boolean isLowStock() {
        return quantity <= reorderLimit;
    }
}