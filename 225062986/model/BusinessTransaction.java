
package com.profitline.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BusinessTransaction {

    private int id;
    private String type;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private String description;
    private LocalDateTime date;

    public BusinessTransaction(int id, String type, String productName,
                               int quantity, BigDecimal unitPrice,
                               BigDecimal amount, String description,
                               LocalDateTime date) {
        this.id = id;
        this.type = type;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
}
