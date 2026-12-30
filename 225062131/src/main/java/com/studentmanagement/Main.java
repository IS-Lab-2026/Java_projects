/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement;
import com.studentmanagement.controller.*;
import com.studentmanagement.model.*;
import com.studentmanagement.view.*;
import java.util.Scanner;

public class Main {

    static Scanner input = new Scanner(System.in);

    // Controllers
    static StudentController studentController = new StudentController();
    static CourseController courseController = new CourseController();
    static DepartmentController departmentController = new DepartmentController();
    static AcademicRecordController recordController = new AcademicRecordController();
    static AttendanceController attendanceController = new AttendanceController();
    static AuthenticationController authenticationController =
            new AuthenticationController();
    static ReportController reportController = new ReportController();

    // Views
    static StudentView studentView = new StudentView();
    static CourseView courseView = new CourseView();
    static DepartmentView departmentView = new DepartmentView();
    static AcademicRecordView recordView = new AcademicRecordView();
    static AttendanceView attendanceView = new AttendanceView();

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("     STUDENT MANAGEMENT SYSTEM");
        System.out.println("==================================");

        boolean loggedIn = false;

        while (!loggedIn) {
            System.out.print("Enter Username: ");
            String username = input.nextLine();

            System.out.print("Enter Password: ");
            String password = input.nextLine();

            if (authenticationController.login(username, password)) {
                System.out.println("Login successful!");
                loggedIn = true;
            } else {
                System.out.println("Invalid username or password!");
            }
        }

        int choice;

        do {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Register Student");
            System.out.println("2. View Students");
            System.out.println("3. Search Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Update Student");
            System.out.println("6. Course Management");
            System.out.println("7. Department Management");
            System.out.println("8. Academic Records Management");
            System.out.println("9. Attendance Management");
            System.out.println("10. Report Generation");
            System.out.println("11. Logout");
            System.out.print("Enter your choice: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:
                    Student student = studentView.getStudentDetails();

                    if (studentController.registerStudent(student)) {
                        System.out.println("Student registered successfully!");
                    } else {
                        System.out.println("Student ID already exists!");
                    }
                    break;

                case 2:
                    for (Student s : studentController.getAllStudents()) {
                        studentView.displayStudent(s);
                        System.out.println("----------------------");
                    }
                    break;

                case 3:
                    System.out.print("Enter Student ID: ");
                    int searchId = input.nextInt();

                    Student foundStudent =
                            studentController.searchStudent(searchId);

                    if (foundStudent != null) {
                        studentView.displayStudent(foundStudent);
                    } else {
                        System.out.println("Student not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Student ID to delete: ");
                    int deleteId = input.nextInt();

                    if (studentController.deleteStudent(deleteId)) {
                        System.out.println("Student deleted successfully!");
                    } else {
                        System.out.println("Student not found!");
                    }
                    break;

                case 5:
                    System.out.print("Enter Student ID to update: ");
                    int updateId = input.nextInt();
                    input.nextLine();

                    System.out.print("Enter new First Name: ");
                    String firstName = input.nextLine();

                    System.out.print("Enter new Last Name: ");
                    String lastName = input.nextLine();

                    System.out.print("Enter new Email: ");
                    String email = input.nextLine();

                    if (studentController.updateStudent(
                            updateId, firstName, lastName, email)) {
                        System.out.println("Student updated successfully!");
                    } else {
                        System.out.println("Student not found!");
                    }
                    break;

                case 6:
                    courseMenu();
                    break;

                case 7:
                    departmentMenu();
                    break;

                case 8:
                    academicRecordMenu();
                    break;

                case 9:
                    attendanceMenu();
                    break;

                case 10:
                    reportMenu();
                    break;

                case 11:
                    authenticationController.logout();
                    System.out.println("Logged out successfully!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 11);

        input.close();
    }

    // COURSE MANAGEMENT
    public static void courseMenu() {

        int choice;

        do {
            System.out.println("\n===== COURSE MANAGEMENT =====");
            System.out.println("1. Add Course");
            System.out.println("2. View Courses");
            System.out.println("3. Search Course");
            System.out.println("4. Update Course");
            System.out.println("5. Delete Course");
            System.out.println("6. Back");
            System.out.print("Enter choice: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:
                    Course course = courseView.getCourseDetails();

                    if (courseController.addCourse(course)) {
                        System.out.println("Course added successfully!");
                    } else {
                        System.out.println("Course ID or code already exists!");
                    }
                    break;

                case 2:
                    for (Course c : courseController.getAllCourses()) {
                        courseView.displayCourse(c);
                        System.out.println("----------------------");
                    }
                    break;

                case 3:
                    System.out.print("Enter Course ID: ");
                    int id = input.nextInt();

                    Course found = courseController.searchCourse(id);

                    if (found != null) {
                        courseView.displayCourse(found);
                    } else {
                        System.out.println("Course not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Course ID: ");
                    int updateId = input.nextInt();
                    input.nextLine();

                    System.out.print("Enter Course Name: ");
                    String name = input.nextLine();

                    System.out.print("Enter Course Code: ");
                    String code = input.nextLine();

                    System.out.print("Enter Credits: ");
                    int credits = input.nextInt();
                    input.nextLine();

                    System.out.print("Enter Department: ");
                    String department = input.nextLine();

                    if (courseController.updateCourse(
                            updateId, name, code, credits, department)) {
                        System.out.println("Course updated successfully!");
                    } else {
                        System.out.println("Course not found!");
                    }
                    break;

                case 5:
                    System.out.print("Enter Course ID to delete: ");
                    int deleteId = input.nextInt();

                    if (courseController.deleteCourse(deleteId)) {
                        System.out.println("Course deleted successfully!");
                    } else {
                        System.out.println("Course not found!");
                    }
                    break;

                case 6:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    // DEPARTMENT MANAGEMENT
    public static void departmentMenu() {

        int choice;

        do {
            System.out.println("\n===== DEPARTMENT MANAGEMENT =====");
            System.out.println("1. Add Department");
            System.out.println("2. View Departments");
            System.out.println("3. Search Department");
            System.out.println("4. Update Department");
            System.out.println("5. Delete Department");
            System.out.println("6. Back");
            System.out.print("Enter choice: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:
                    Department department =
                            departmentView.getDepartmentDetails();

                    if (departmentController.addDepartment(department)) {
                        System.out.println("Department added successfully!");
                    } else {
                        System.out.println("Department ID or code already exists!");
                    }
                    break;

                case 2:
                    for (Department d : departmentController.getAllDepartments()) {
                        departmentView.displayDepartment(d);
                        System.out.println("----------------------");
                    }
                    break;

                case 3:
                    System.out.print("Enter Department ID: ");
                    int id = input.nextInt();

                    Department found =
                            departmentController.searchDepartment(id);

                    if (found != null) {
                        departmentView.displayDepartment(found);
                    } else {
                        System.out.println("Department not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Department ID: ");
                    int updateId = input.nextInt();
                    input.nextLine();

                    System.out.print("Enter Department Name: ");
                    String name = input.nextLine();

                    System.out.print("Enter Department Code: ");
                    String code = input.nextLine();

                    System.out.print("Enter Description: ");
                    String description = input.nextLine();

                    if (departmentController.updateDepartment(
                            updateId, name, code, description)) {
                        System.out.println("Department updated successfully!");
                    } else {
                        System.out.println("Department not found!");
                    }
                    break;

                case 5:
                    System.out.print("Enter Department ID to delete: ");
                    int deleteId = input.nextInt();

                    if (departmentController.deleteDepartment(deleteId)) {
                        System.out.println("Department deleted successfully!");
                    } else {
                        System.out.println("Department not found!");
                    }
                    break;

                case 6:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    // ACADEMIC RECORDS MANAGEMENT
    public static void academicRecordMenu() {

        int choice;

        do {
            System.out.println("\n===== ACADEMIC RECORDS MANAGEMENT =====");
            System.out.println("1. Add Academic Record");
            System.out.println("2. View All Records");
            System.out.println("3. Search Record");
            System.out.println("4. Search by Student ID");
            System.out.println("5. Update Record");
            System.out.println("6. Delete Record");
            System.out.println("7. Back");
            System.out.print("Enter choice: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:
                    AcademicRecord record = recordView.getRecordDetails();

                    if (recordController.addRecord(record)) {
                        System.out.println("Record added successfully!");
                    } else {
                        System.out.println("Record ID already exists!");
                    }
                    break;

                case 2:
                    for (AcademicRecord r : recordController.getAllRecords()) {
                        recordView.displayRecord(r);
                        System.out.println("----------------------");
                    }
                    break;

                case 3:
                    System.out.print("Enter Record ID: ");
                    int id = input.nextInt();

                    AcademicRecord found = recordController.searchRecord(id);

                    if (found != null) {
                        recordView.displayRecord(found);
                    } else {
                        System.out.println("Record not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Student ID: ");
                    int studentId = input.nextInt();

                    for (AcademicRecord r :
                            recordController.searchByStudentId(studentId)) {
                        recordView.displayRecord(r);
                        System.out.println("----------------------");
                    }
                    break;

                case 5:
                    System.out.print("Enter Record ID: ");
                    int updateId = input.nextInt();
                    input.nextLine();

                    System.out.print("Enter Course Code: ");
                    String courseCode = input.nextLine();

                    System.out.print("Enter Marks: ");
                    double marks = input.nextDouble();
                    input.nextLine();

                    System.out.print("Enter Grade: ");
                    String grade = input.nextLine();

                    System.out.print("Enter Semester: ");
                    String semester = input.nextLine();

                    if (recordController.updateRecord(
                            updateId, courseCode, marks, grade, semester)) {
                        System.out.println("Record updated successfully!");
                    } else {
                        System.out.println("Record not found!");
                    }
                    break;

                case 6:
                    System.out.print("Enter Record ID to delete: ");
                    int deleteId = input.nextInt();

                    if (recordController.deleteRecord(deleteId)) {
                        System.out.println("Record deleted successfully!");
                    } else {
                        System.out.println("Record not found!");
                    }
                    break;

                case 7:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);
    }

    // ATTENDANCE MANAGEMENT
    public static void attendanceMenu() {

        int choice;

        do {
            System.out.println("\n===== ATTENDANCE MANAGEMENT =====");
            System.out.println("1. Add Attendance");
            System.out.println("2. View All Attendance");
            System.out.println("3. Search Attendance");
            System.out.println("4. Search by Student ID");
            System.out.println("5. Update Attendance");
            System.out.println("6. Delete Attendance");
            System.out.println("7. Back");
            System.out.print("Enter choice: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:
                    Attendance attendance =
                            attendanceView.getAttendanceDetails();

                    if (attendanceController.addAttendance(attendance)) {
                        System.out.println("Attendance added successfully!");
                    } else {
                        System.out.println("Attendance ID already exists!");
                    }
                    break;

                case 2:
                    for (Attendance a :
                            attendanceController.getAllAttendance()) {
                        attendanceView.displayAttendance(a);
                        System.out.println("----------------------");
                    }
                    break;

                case 3:
                    System.out.print("Enter Attendance ID: ");
                    int id = input.nextInt();

                    Attendance found =
                            attendanceController.searchAttendance(id);

                    if (found != null) {
                        attendanceView.displayAttendance(found);
                    } else {
                        System.out.println("Attendance not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Student ID: ");
                    int studentId = input.nextInt();

                    for (Attendance a :
                            attendanceController.searchByStudentId(studentId)) {
                        attendanceView.displayAttendance(a);
                        System.out.println("----------------------");
                    }
                    break;

                case 5:
                    System.out.print("Enter Attendance ID: ");
                    int updateId = input.nextInt();
                    input.nextLine();

                    System.out.print("Enter Course Code: ");
                    String courseCode = input.nextLine();

                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    String date = input.nextLine();

                    System.out.print("Enter Status (Present/Absent): ");
                    String status = input.nextLine();

                    if (attendanceController.updateAttendance(
                            updateId, courseCode, date, status)) {
                        System.out.println("Attendance updated successfully!");
                    } else {
                        System.out.println("Attendance not found!");
                    }
                    break;

                case 6:
                    System.out.print("Enter Attendance ID to delete: ");
                    int deleteId = input.nextInt();

                    if (attendanceController.deleteAttendance(deleteId)) {
                        System.out.println("Attendance deleted successfully!");
                    } else {
                        System.out.println("Attendance not found!");
                    }
                    break;

                case 7:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);
    }

    // REPORT GENERATION
    public static void reportMenu() {

        int choice;

        do {
            System.out.println("\n===== REPORT GENERATION =====");
            System.out.println("1. Student Report");
            System.out.println("2. Course Report");
            System.out.println("3. Department Report");
            System.out.println("4. Academic Records Report");
            System.out.println("5. Attendance Report");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter choice: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:
                    reportController.generateStudentReport(
                            studentController.getAllStudents());
                    break;

                case 2:
                    reportController.generateCourseReport(
                            courseController.getAllCourses());
                    break;

                case 3:
                    reportController.generateDepartmentReport(
                            departmentController.getAllDepartments());
                    break;

                case 4:
                    reportController.generateAcademicReport(
                            recordController.getAllRecords());
                    break;

                case 5:
                    reportController.generateAttendanceReport(
                            attendanceController.getAllAttendance());
                    break;

                case 6:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }}