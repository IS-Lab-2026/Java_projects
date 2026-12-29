package attendance;
import attendance.model.LectureSession;
import attendance.model.Course;
import attendance.model.Student;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    private List<Student> students;
    private List<Course> courses;
    private List<LectureSession> sessions;

    public DataManager() {
        students = new ArrayList<>();
        courses = new ArrayList<>();
        sessions = new ArrayList<>();
    }

    public List<Student> getStudents() {
        return students;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<LectureSession> getSessions() {
        return sessions;
    }

   public void addStudent(Student student) {

    if (findStudent(student.getRegNo()) == null) {

        students.add(student);

    } else {

        System.out.println(
                "Student already exists."
        );
    }
}

  public void addCourse(Course course) {

    if (findCourse(course.getCode()) == null) {

        courses.add(course);

    } else {

        System.out.println(
                "Course already exists."
        );
    }
}

    public void addSession(LectureSession session) {
        sessions.add(session);
    }

    public Student findStudent(String regNo) {
        for (Student s : students) {
            if (s.getRegNo().equalsIgnoreCase(regNo)) {
                return s;
            }
        }
        return null;
    }

    public Course findCourse(String code) {
        for (Course c : courses) {
            if (c.getCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    public double getAttendancePercentage(String regNo,
                                          String courseCode) {

        int attended = 0;
        int total = 0;

        for (LectureSession session : sessions) {

            if (session.getCourseCode()
                    .equalsIgnoreCase(courseCode)) {

                total++;

                LectureSession.Status status =
                        session.getStatus(regNo);

                if (status ==
                        LectureSession.Status.PRESENT
                        ||
                        status ==
                        LectureSession.Status.LATE) {

                    attended++;
                }
            }
        }

        if (total == 0) {
            return 0;
        }

        return (attended * 100.0) / total;
    }
    public void saveData() {

    try {

        ObjectOutputStream out =
                new ObjectOutputStream(
                        new FileOutputStream("attendance.dat"));

        out.writeObject(students);
        out.writeObject(courses);
        out.writeObject(sessions);

        out.close();

    } catch (Exception e) {

        e.printStackTrace();
    }
}
    @SuppressWarnings("unchecked")
public void loadData() {

    try {

        ObjectInputStream in =
                new ObjectInputStream(
                        new FileInputStream("attendance.dat"));

        students =
                (List<Student>) in.readObject();

        courses =
                (List<Course>) in.readObject();

        sessions =
                (List<LectureSession>) in.readObject();

        in.close();

    } catch (Exception e) {

        System.out.println(
                "No previous data found."
        );
    }
}
public boolean deleteStudent(String regNo) {

    Student student = findStudent(regNo);

    if (student != null) {

        students.remove(student);

        return true;
    }

    return false;
}
public boolean deleteCourse(String code) {

    Course course = findCourse(code);

    if (course != null) {

        courses.remove(course);

        return true;
    }

    return false;
}
}