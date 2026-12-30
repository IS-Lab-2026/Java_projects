# Student Management System (Java Console + File Storage)

A Java console application to manage students, courses, departments, academic records, attendance, and reports.

## Tech Stack
- Java 17
- Maven
- File-based storage (`students.txt`, `courses.txt`, `departments.txt`, `attendance.txt`, `academic_records.txt`)

## Default Login
- Username: `admin`
- Password: `admin123`

## Features
- Login / Logout
- Student management: register, view, search, update, delete
- Course management: add, view, search, update, delete
- Department management: add, view, search, update, delete
- Academic records: add, view, search, update, delete, search by student ID
- Attendance: add, view, search, update, delete, search by student ID
- Report generation for all modules

## How to Run
1. Open the project in Apache NetBeans (or any IDE with Maven support).
2. Build: `mvn clean compile`
3. Run: `mvn exec:java` or run `com.studentmanagement.Main`.

## Project Structure
```text
src/main/java/com/studentmanagement/
├── Main.java
├── controller/
│   ├── AuthenticationController.java
│   ├── StudentController.java
│   ├── CourseController.java
│   ├── DepartmentController.java
│   ├── AcademicRecordController.java
│   ├── AttendanceController.java
│   └── ReportController.java
├── database/
│   └── FileManager.java
├── model/
│   ├── User.java
│   ├── Student.java
│   ├── Course.java
│   ├── Department.java
│   ├── AcademicRecord.java
│   └── Attendance.java
└── view/
    ├── LoginView.java
    ├── StudentView.java
    ├── CourseView.java
    ├── DepartmentView.java
    ├── AcademicRecordView.java
    └── AttendanceView.java