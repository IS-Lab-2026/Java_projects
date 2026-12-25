package com.kigalimarket.util;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class FormatUtil {

    private static final DecimalFormat RWF_FORMAT = new DecimalFormat("#,##0");
    private static final DecimalFormat QTY_FORMAT = new DecimalFormat("#,##0.##");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private FormatUtil() {
        // Utility class
    }

    public static String formatRwf(double amount) {
        return RWF_FORMAT.format(amount) + " RWF";
    }

    public static String formatNumber(double value) {
        return RWF_FORMAT.format(value);
    }

    public static String formatQuantity(double quantity) {
        return QTY_FORMAT.format(quantity);
    }

    public static String today() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static boolean isValidDate(String dateText) {
        if (dateText == null || dateText.isBlank()) {
            return false;
        }
        try {
            LocalDate.parse(dateText.trim(), DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    public static Double parsePositiveDouble(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return null;
        }
        try {
            String cleaned = rawText.trim().replace(",", "").replace(" ", "");
            double value = Double.parseDouble(cleaned);
            if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}