# StudyMate – Student Study Planner

## 1. Project overview

StudyMate is a desktop application designed to help students organize their academic work. It brings subject information, assignment deadlines, available study time, and suggested study sessions together in one place.

The application is built with Java Swing and follows the Model–View–Controller (MVC) approach. It uses JDBC to communicate with a local SQLite database, allowing information to be saved and accessed on the same computer.

## 2. Main features

- **Dashboard:** Displays an overview of subjects, assignments, completed tasks, and pending tasks.
- **Subject management:** Allows students to add, update, view, and delete subject details.
- **Assignment management:** Records assignment titles, descriptions, due dates, estimated work hours, and priorities. Students can also mark assignments as completed.
- **Availability management:** Records periods when a student is available to study and periods when they are busy.
- **Study timetable:** Creates suggested study sessions using unfinished assignments and the available time blocks entered by the student.

The timetable generator uses predefined planning rules. It is intended to provide a starting point, so students should review the suggested sessions and make changes when necessary.

## 3. Technologies used

- Java 17
- Java Swing
- Apache Maven
- JDBC
- SQLite
- Apache NetBeans (recommended IDE)

## 4. Project structure

The project is organized into packages according to their responsibilities:

- **model:** Contains the main application objects, including `Subject`, `Assignment`, `Availability`, and `StudySession`.
- **view:** Contains the application window, dashboard, tables, forms, and other interface components.
- **controller:** Receives actions from the interface and coordinates the work between the view and the application's data and services.
- **dao:** Contains the classes responsible for saving, retrieving, updating, and deleting information in the database.
- **service:** Contains the study-planning rules used to generate suggested sessions.
- **config:** Contains the database connection settings and connection utility.

This structure separates the user interface, application logic, and database operations, making the project easier to understand and maintain.

## 5. Requirements

- JDK 17 or later
- Apache NetBeans with Maven support
- Internet access during the first Maven build so that Maven can download the required dependencies

## 6. How to open and run the project

1. Extract the `StudyMate.zip` archive.
2. Open Apache NetBeans.
3. Select **File → Open Project**.
4. Choose the extracted `StudyMate_Maven_MVC` folder, which contains the `pom.xml` file.
5. Allow Maven to download the required dependencies.
6. Right-click the project and select **Clean and Build**.
7. After a successful build, right-click the project and select **Run**.

The main class is `com.studymate.Main`.

## 7. Database information

StudyMate uses SQLite for local data storage. When the application starts for the first time, it initializes the required tables and creates the database file at:

`data/studymate.db`

The database connection URL is configured in `src/main/resources/db.properties`. The default setting is:

`jdbc:sqlite:data/studymate.db`

SQLite is included as a project dependency through Maven. A separate MySQL server is not required for this version of the application.

## 8. Project scope and limitations

StudyMate is designed as an offline, single-user desktop application. Its study timetable is generated using predefined rules rather than artificial intelligence. The quality of the suggested timetable depends on the assignment details and availability periods entered by the student.

The application is intended to support students in planning their academic responsibilities; it does not replace personal judgment when deciding how to use study time.

## 9. Troubleshooting

- If Maven dependencies are not available, check the internet connection and reload the Maven project.
- If the first build fails, try **Clean and Build** again after Maven has downloaded the dependencies.
- If the application cannot connect to the database, check the database URL in `db.properties`.
- Avoid deleting `data/studymate.db` unless you intend to remove the information saved in the application.
