Student Clearance Management System

A Java Swing desktop application for registering students and managing clearance records.

Features
- Register students
- Save clearance requests and department decisions
- View saved clearance records
- 
 Technologies
Java 17, Swing, MySQL, JDBC, Maven and NetBeans.

 Architecture
The project follows the Model-View-Controller (MVC) pattern.

 How to Run
1. Open the project in NetBeans.
2. Set up the `student_clearance_db` database and update `DBConnection.java` with your local MySQL credentials.
3. Set the main class in `pom.xml` to `StudentView` or `ClearanceView` using its full package name.
4. Build and run the project.
