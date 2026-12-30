package connect;

public class Student extends User {
    public Student(int id, String name, String email, int campusId) {
        super(id, name, email, campusId);
    }

    @Override
    public String getRole() { return "STUDENT"; }
}
