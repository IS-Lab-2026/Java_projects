package com.marketdecision.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import com.marketdecision.model.Market;

public class CostCalculator {

    public BigDecimal calculateGoodsCost(BigDecimal pricePerKg, BigDecimal quantityKg) {
        Objects.requireNonNull(pricePerKg, "pricePerKg must not be null");
        Objects.requireNonNull(quantityKg, "quantityKg must not be null");
        if (pricePerKg.compareTo(BigDecimal.ZERO) < 0 || quantityKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price and quantity must be non-negative");
        }
        return pricePerKg.multiply(quantityKg).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTrueTotalCost(
            BigDecimal pricePerKg,
            BigDecimal quantityKg,
            Market market
    ) {
        Objects.requireNonNull(market, "market must not be null");
        BigDecimal goodsCost = calculateGoodsCost(pricePerKg, quantityKg);
        return goodsCost.add(market.getTransportCost()).setScale(2, RoundingMode.HALF_UP);
    }
}