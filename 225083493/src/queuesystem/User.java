package queuesystem;

/** A logged-in person: a visitor (kiosk) or a staff member with an assigned counter. */
public class User {
    private final String username;
    private final String role;
    private final int counter;

    public User(String username, String role, int counter) {
        this.username = username;
        this.role = role;
        this.counter = counter;
    }

    public String getUsername() { return username; }
    public int getCounter() { return counter; }
    public boolean isStaff() { return "STAFF".equals(role); }
}
