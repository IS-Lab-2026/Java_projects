package connect;

/** Organizers can also create and delete their own events. */
public class Organizer extends User {
    public Organizer(int id, String name, String email, int campusId) {
        super(id, name, email, campusId);
    }

    @Override
    public String getRole() { return "ORGANIZER"; }
}
