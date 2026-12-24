package com.marketdecision.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.marketdecision.model.PriceEntry;

public class PriceValidator {
    public enum Flag {
        OK,
        STALE,
        OUTLIER_HIGH,
        OUTLIER_LOW
    }

    public record ValidationReport(PriceEntry entry, Set<Flag> flags, String reason) {
        public boolean isClean() {
            return flags.size() == 1 && flags.contains(Flag.OK);
        }
    }

    private final long maxAgeHours;
    private final BigDecimal outlierThresholdRatio;

    public PriceValidator(long maxAgeHours, BigDecimal outlierThresholdRatio) {
        if (maxAgeHours <= 0) {
            throw new IllegalArgumentException("maxAgeHours must be positive");
        }
        this.maxAgeHours = maxAgeHours;
        this.outlierThresholdRatio = Objects.requireNonNull(outlierThresholdRatio);
    }

    public ValidationReport validate(
            PriceEntry entry,
            Collection<BigDecimal> peerNormalizedPrices,
            LocalDateTime now,
            UnitConverter converter
    ) {
        Objects.requireNonNull(entry, "entry must not be null");
        Objects.requireNonNull(now, "now must not be null");
        Objects.requireNonNull(converter, "converter must not be null");

        Set<Flag> flags = EnumSet.noneOf(Flag.class);
        List<String> reasons = new ArrayList<>();

        long ageHours = Duration.between(entry.getRecordedAt(), now).toHours();
        if (ageHours > maxAgeHours) {
            flags.add(Flag.STALE);
            reasons.add("Age is " + ageHours + "h (limit: " + maxAgeHours + "h)");
        }

        if (peerNormalizedPrices != null && peerNormalizedPrices.size() >= 2) {
            BigDecimal sum = BigDecimal.ZERO;
            for (BigDecimal p : peerNormalizedPrices) {
                sum = sum.add(p);
            }
            BigDecimal avg = sum.divide(
                    BigDecimal.valueOf(peerNormalizedPrices.size()),
                    new MathContext(10, RoundingMode.HALF_UP)
            );
            BigDecimal entryPrice = converter.toPricePerKg(entry);

            BigDecimal highLimit = avg.multiply(BigDecimal.ONE.add(outlierThresholdRatio));
            BigDecimal lowLimit = avg.multiply(BigDecimal.ONE.subtract(outlierThresholdRatio));

            if (entryPrice.compareTo(highLimit) > 0) {
                flags.add(Flag.OUTLIER_HIGH);
                reasons.add("Price/kg " + entryPrice + " exceeds +40% peer avg");
            } else if (entryPrice.compareTo(lowLimit) < 0) {
                flags.add(Flag.OUTLIER_LOW);
                reasons.add("Price/kg " + entryPrice + " below -40% peer avg");
            }
        }

        if (flags.isEmpty()) {
            flags.add(Flag.OK);
            return new ValidationReport(entry, flags, "Fresh and within expected range");
        }
        return new ValidationReport(entry, flags, String.join("; ", reasons));
    }
}