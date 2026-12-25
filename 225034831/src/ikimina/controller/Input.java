package ikimina.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Turns text typed by the user into numbers and dates, with clear error messages. */
final class Input {
    private Input() {}

    static String text(String s) { return s == null ? "" : s.trim(); }

    static double number(String s, String what) {
        try {
            double d = Double.parseDouble(text(s).replace(",", ""));
            if (Double.isNaN(d) || Double.isInfinite(d)) throw new NumberFormatException();
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a number");
        }
    }

    static int whole(String s, String what) {
        try {
            return Integer.parseInt(text(s));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number");
        }
    }

    /** Empty text means today. */
    static LocalDate date(String s) {
        String t = text(s);
        if (t.isEmpty()) return LocalDate.now();
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must look like 2026-11-30");
        }
    }
}
