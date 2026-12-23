package com.kigalimarket.model;

public class ShoppingItem {
    private Product product;
    private double quantity;

    public ShoppingItem() {
    }

    public ShoppingItem(Product product, double quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }
}