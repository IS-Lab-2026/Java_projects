package com.marketdecision.model;

import java.math.BigDecimal;

public enum UnitType {
    KG("Kilogram", BigDecimal.ONE, true),
    SACK_50KG("50kg Sack", new BigDecimal("50"), true),
    SACK_100KG("100kg Sack", new BigDecimal("100"), true),
    BUCKET_20L("20L Bucket", new BigDecimal("20"), true),
    BUNDLE("Bundle", null, false);

    private final String label;
    private final BigDecimal defaultKgFactor;
    private final boolean weightConvertible;

    UnitType(String label, BigDecimal defaultKgFactor, boolean weightConvertible) {
        this.label = label;
        this.defaultKgFactor = defaultKgFactor;
        this.weightConvertible = weightConvertible;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getDefaultKgFactor() {
        return defaultKgFactor;
    }

    public boolean isWeightConvertible() {
        return weightConvertible;
    }
}