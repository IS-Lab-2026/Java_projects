package com.marketdecision.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LocationService {
    private static final double EARTH_RADIUS_KM = 6371.0;

    public double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    public BigDecimal calculateDeliveryFee(
            double distanceKm,
            BigDecimal baseFee,
            BigDecimal ratePerKm,
            BigDecimal subtotal,
            BigDecimal freeDeliveryMin
    ) {
        if (subtotal != null && freeDeliveryMin != null
                && freeDeliveryMin.compareTo(BigDecimal.ZERO) > 0
                && subtotal.compareTo(freeDeliveryMin) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal dist = BigDecimal.valueOf(Math.max(0.0, distanceKm));
        BigDecimal fee = baseFee.add(dist.multiply(ratePerKm));
        return fee.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal combinedTotal(BigDecimal goodsSubtotal, BigDecimal deliveryFee) {
        return goodsSubtotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP);
    }
}