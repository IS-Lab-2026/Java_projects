package celts;

public record Session(String username, String name, int borrower, boolean admin) {
  void requireAdmin() {
    InputValidator.check(admin, "Admin access required.");
  }
}
