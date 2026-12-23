package edu.unibank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class RwfAmounts {

    private RwfAmounts() {
    }

    public static long toUnits(BigDecimal amount) {
        return amount.setScale(0, RoundingMode.UNNECESSARY).longValueExact();
    }

    public static BigDecimal fromUnits(long amount) {
        return BigDecimal.valueOf(amount);
    }
}
