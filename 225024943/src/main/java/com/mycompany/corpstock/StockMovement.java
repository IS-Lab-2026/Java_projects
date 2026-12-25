package com.mycompany.corpstock;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StockMovement {
    private final String firmId;
    private final String sku;
    private final String productName;
    private final String type; // "IN", "OUT", "ADJUSTMENT"
    private final int qtyChange;
    private final String timestamp;

    public StockMovement(String firmId, String sku, String productName, String type, int qtyChange) {
        this.firmId = firmId;
        this.sku = sku;
        this.productName = productName;
        this.type = type;
        this.qtyChange = qtyChange;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getFirmId() { return firmId; }
    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    public String getType() { return type; }
    public int getQtyChange() { return qtyChange; }
    public String getTimestamp() { return timestamp; }
}