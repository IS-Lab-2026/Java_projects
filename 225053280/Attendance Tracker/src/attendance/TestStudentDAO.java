package attendance;

import attendance.model.StudentDAO;
import attendance.model.Student;

public class TestStudentDAO {

    public static void main(String[] args) {

        StudentDAO dao = new StudentDAO();

        Student student =
                new Student(
                        "225053280",
                        "Niyubahwe",
                        "Information Systems"
                );

        boolean result =
                dao.addStudent(student);

        if (result) {

            System.out.println(
                    "Student saved successfully!"
            );

        } else {

            System.out.println(
                    "Student save failed!"
            );
        }
    }
}