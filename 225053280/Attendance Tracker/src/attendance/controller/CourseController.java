
package attendance.controller;

import attendance.model.Course;
import attendance.model.CourseDAO;

public class CourseController {

    private CourseDAO dao;

    public CourseController() {
        dao = new CourseDAO();
    }

    public boolean addCourse(Course course) {
        return dao.addCourse(course);
    }

    public boolean courseExists(String code) {
        return dao.courseExists(code);
    }

    public String getAllCourses() {
        return dao.getAllCourses();
    }

    public boolean deleteCourse(String code) {
        return dao.deleteCourse(code);
    }
}
