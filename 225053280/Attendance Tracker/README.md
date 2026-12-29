
# University Student Attendance Tracker

## About the Project

The University Student Attendance Tracker is a simple desktop application I developed using Java Swing and MySQL. Its purpose is to make it easier to manage students, courses, and class attendance in one place.

Instead of keeping attendance records manually, the application allows users to register students, add courses, enroll students in courses, and record their attendance. It also provides reports that show attendance percentages and whether students meet the attendance requirement for exams.

This project helped me practise Java programming, graphical user interfaces, database connectivity, and organizing code into separate classes.

## Main Features

- **Student management:** Add students, view registered students, and delete student records.
- **Course management:** Add courses, view available courses, and delete courses.
- **Course enrollment:** Enroll an existing student in an existing course, prevent duplicate enrollments, and view enrollments.
- **Attendance recording:** Mark an enrolled student as `PRESENT`, `LATE`, `EXCUSED`, or `ABSENT` and view recorded attendance.
- **Attendance report:** View a student's attendance percentage for a selected course.
- **Exam eligibility report:** Show `ELIGIBLE` for attendance of 75% or above, and `NOT ELIGIBLE` below 75%.

## Technologies Used

- **Java:** Application logic
- **Java Swing:** Desktop interface and buttons
- **MySQL:** Stores the application data
- **JDBC:** Connects Java to MySQL
- **NetBeans:** Used to develop and run the project
- **MySQL Workbench:** Used to inspect the database

## How the Project Is Organized

The code follows a simple Model-View-Controller (MVC) structure:

- **Model (`attendance.model`):** Contains the student and course models, database connection, and DAO classes that communicate with MySQL.
- **View (`attendance.view`):** Contains `MainFrame.java`, the window users interact with.
- **Controller (`attendance.controller`):** Contains `StudentController`, `CourseController`, `EnrollmentController`, and `AttendanceController`. These connect the interface to the data operations.

For example, when a user clicks **Add Course**, `MainFrame` calls `CourseController`, which uses `CourseDAO` to save the course in MySQL.

## Database

The MySQL database is named `attendance_tracker` and uses four tables:

| Table | Purpose |
| --- | --- |
| `students` | Stores registration numbers, names, and departments |
| `courses` | Stores course codes and names |
| `enrollments` | Links students to their courses |
| `attendance` | Stores attendance dates and statuses |

The eligibility report is calculated from enrollment and attendance data, so it does not need its own table.

## How to Run the Application

1. Install Java, NetBeans, MySQL Server, and MySQL Workbench.
2. Download or clone this repository and open the Java project in NetBeans.
3. Set up a MySQL database named `attendance_tracker` with the four tables required by the project. The table structure must match the SQL queries in the DAO classes.
4. In `attendance.model.DBConnection`, configure the JDBC URL, database username, and password for your local MySQL server. **Do not publish a real database password on GitHub.**
5. Make sure the MySQL JDBC driver is available in the project's libraries.
6. Start MySQL, then build and run the project in NetBeans.
7. Open `MainFrame` to use the Attendance Tracker.

**Note:** The repository must include the required database schema or setup instructions for another person to recreate the database. The source code alone does not automatically create the tables.

## How to Use It

1. Click **Add Student** to register a student.
2. Click **Add Course** to create a course.
3. Click **Enroll Student** and enter the student's registration number and course code.
4. Click **Mark Attendance** to record an attendance status for an enrolled student.
5. Use **View Students**, **View Courses**, **View Enrollments**, or **View Attendance** to check saved records.
6. Click **Attendance Report** to see attendance percentages for a course.
7. Click **Eligibility Report** to see whether enrolled students meet the 75% attendance requirement.

## How Attendance Percentage Is Calculated

In the current version, `PRESENT` and `LATE` count toward attendance. `EXCUSED` and `ABSENT` do not. The percentage is based on the attendance records saved for a student in a course:

**Attendance percentage = (PRESENT or LATE records / all recorded attendance entries) × 100**

A percentage of **75% or more** is marked **ELIGIBLE**. This calculation uses recorded entries, not a separate class timetable, so missing entries for unrecorded class sessions are not counted.

## Project Status

The main student, course, enrollment, attendance, and reporting features have been implemented. The project has built successfully in NetBeans, and records were checked in MySQL Workbench.

## Conclusion

This project provides a straightforward way to manage university student attendance through a desktop application. Building it gave me practical experience with Java Swing, MySQL, JDBC, and organizing a Java project into models, views, and controllers.
