package com.marketdecision.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class PriceEntry {
    private final String id;
    private final Market market;
    private final Product product;
    private final BigDecimal price;
    private final UnitType unitType;
    private final LocalDateTime recordedAt;

    public PriceEntry(
            String id,
            Market market,
            Product product,
            BigDecimal price,
            UnitType unitType,
            LocalDateTime recordedAt
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("PriceEntry ID must not be blank");
        }
        this.id = id.trim();
        this.market = Objects.requireNonNull(market, "Market must not be null");
        this.product = Objects.requireNonNull(product, "Product must not be null");
        this.price = Objects.requireNonNull(price, "Price must not be null");
        if (this.price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        this.unitType = Objects.requireNonNull(unitType, "UnitType must not be null");
        this.recordedAt = Objects.requireNonNull(recordedAt, "Timestamp must not be null");
    }

    public String getId() { return id; }
    public Market getMarket() { return market; }
    public Product getProduct() { return product; }
    public BigDecimal getPrice() { return price; }
    public UnitType getUnitType() { return unitType; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}