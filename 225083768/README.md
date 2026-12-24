# Student Management System

A Java Swing desktop application for managing student records, built with the MVC pattern and a MySQL database.

**Author:** Gaëlle
**Registration number:** 225083768
**Programme:** Information Systems, Year 2, University of Rwanda

## Features

- Add, update and delete students
- Search by name or registration number
- Show the total number of registered students
- Input validation and duplicate registration number check
- Records are saved in MySQL

## Project structure

| Part | File | Role |
|---|---|---|
| Model | `Student.java`, `StudentDAO.java` | Student data and database operations |
| View | `StudentView.java` | The window, form and table |
| Controller | `StudentController.java` | Handles buttons and input validation |
| Database | `DatabaseConnection.java` | Connects to MySQL |
| Start | `StudentManagementSystem.java` | Launches the application |

## Requirements

- JDK and Apache NetBeans
- MySQL Server 8.0
- Maven (included with NetBeans), which downloads MySQL Connector/J

## How to run

1. Run `student_management.sql` in MySQL Workbench to create the database and table.
2. In `DatabaseConnection.java`, replace `YourPassword` with your MySQL password. Change `USER` if you do not use `root`.
3. Open the project in NetBeans.
4. Right-click the project and choose **Clean and Build**.
5. Press **F6** to run.
