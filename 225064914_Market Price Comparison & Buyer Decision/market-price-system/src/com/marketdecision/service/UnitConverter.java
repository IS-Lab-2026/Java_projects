package com.marketdecision.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

import com.marketdecision.model.PriceEntry;
import com.marketdecision.model.UnitType;

public class UnitConverter {
    private static final MathContext CALC_CONTEXT = new MathContext(10, RoundingMode.HALF_UP);

    public BigDecimal toPricePerKg(PriceEntry entry) {
        Objects.requireNonNull(entry, "PriceEntry must not be null");
        UnitType unit = entry.getUnitType();
        if (!unit.isWeightConvertible() || unit.getDefaultKgFactor() == null) {
            throw new IllegalArgumentException(
                    "Unit " + unit + " requires an explicit kg weight override"
            );
        }
        return toPricePerKg(entry, unit.getDefaultKgFactor());
    }

    public BigDecimal toPricePerKg(PriceEntry entry, BigDecimal kgPerUnit) {
        Objects.requireNonNull(entry, "PriceEntry must not be null");
        Objects.requireNonNull(kgPerUnit, "kgPerUnit must not be null");
        if (kgPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("kgPerUnit must be greater than zero");
        }
        return entry.getPrice()
                .divide(kgPerUnit, CALC_CONTEXT)
                .setScale(2, RoundingMode.HALF_UP);
    }
}