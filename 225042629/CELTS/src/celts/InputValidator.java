package celts;

import java.time.LocalDate;

final class InputValidator {
  static void check(boolean good, String error) {
    if (!good) throw new IllegalArgumentException(error);
  }

  static String text(String v, int limit) {
    v = v.strip();
    check(
        !v.isBlank() && v.length() <= limit,
        "Enter all required fields (maximum " + limit + " characters).");
    return v;
  }

  static String phone(String v) {
    v = v.replace(" ", "").replace("-", "");
    check(v.matches("[+]?[0-9]{7,15}"), "Telephone requires 7 to 15 digits.");
    return v;
  }

  static LocalDate date(String v) {
    try {
      return LocalDate.parse(v.strip());
    } catch (Exception e) {
      throw new IllegalArgumentException("Use a valid date in YYYY-MM-DD format.");
    }
  }
}
