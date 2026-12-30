package connect;

/** Base class for everyone who uses the system. */
public abstract class User {
    protected final int id;
    protected final String name;
    protected final String email;
    protected final int campusId;

    public User(int id, String name, String email, int campusId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.campusId = campusId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getCampusId() { return campusId; }

    /** Returns STUDENT or ORGANIZER (the value stored in the database). */
    public abstract String getRole();

    @Override
    public String toString() {
        return name + " [" + getRole() + "]";
    }
}
