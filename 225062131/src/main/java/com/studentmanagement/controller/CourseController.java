/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;
import com.studentmanagement.model.Course;
import com.studentmanagement.database.FileManager;
import java.util.ArrayList;

public class CourseController {

    private ArrayList<Course> courses = new ArrayList<>();

    private final String fileName = "courses.txt";

    // Load courses when the controller starts
    public CourseController() {
        loadCourses();
    }

    // Add course
    public boolean addCourse(Course course) {

        for (Course c : courses) {
            if (c.getCourseId() == course.getCourseId()
                    || c.getCourseCode().equalsIgnoreCase(course.getCourseCode())) {
                return false;
            }
        }

        courses.add(course);
        saveCourses();

        return true;
    }

    // View all courses
    public ArrayList<Course> getAllCourses() {
        return courses;
    }

    // Search course
    public Course searchCourse(int id) {

        for (Course c : courses) {
            if (c.getCourseId() == id) {
                return c;
            }
        }

        return null;
    }

    // Update course
    public boolean updateCourse(int id, String name,
                                String code, int credits, String department) {

        Course course = searchCourse(id);

        if (course != null) {
            course.setCourseName(name);
            course.setCourseCode(code);
            course.setCredits(credits);
            course.setDepartment(department);

            saveCourses();
            return true;
        }

        return false;
    }

    // Delete course
    public boolean deleteCourse(int id) {

        Course course = searchCourse(id);

        if (course != null) {
            courses.remove(course);
            saveCourses();
            return true;
        }

        return false;
    }

    // Save courses to file
    private void saveCourses() {

        ArrayList<String> data = new ArrayList<>();

        for (Course c : courses) {

            String record = c.getCourseId() + "|"
                    + c.getCourseName() + "|"
                    + c.getCourseCode() + "|"
                    + c.getCredits() + "|"
                    + c.getDepartment();

            data.add(record);
        }

        FileManager.saveData(fileName, data);
    }

    // Load courses from file
    private void loadCourses() {

        ArrayList<String> data = FileManager.readData(fileName);

        for (String record : data) {

            String[] details = record.split("\\|", -1);

            if (details.length == 5) {

                try {
                    Course course = new Course(
                            Integer.parseInt(details[0]),
                            details[1],
                            details[2],
                            Integer.parseInt(details[3]),
                            details[4]
                    );

                    courses.add(course);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid course record: " + record);
                }
            }
        }
    }
}
