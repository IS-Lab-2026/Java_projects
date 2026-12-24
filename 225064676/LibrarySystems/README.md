# Library Management System

## 1. Project Overview

The Library Management System is a Java desktop application developed to help librarians manage library activities efficiently. It allows users to manage books, students, borrowing records, and returns through a graphical user interface.

The system uses MySQL to store and manage library records.

## 2. Main Features

- **User Authentication:** Register and log in securely.
- **Role Management:** Supports Administrator and Librarian roles.
- **Book Management:** Add, view, update, search, and manage books.
- **Student Management:** Register and manage student information.
- **Borrowing Management:** Record book borrowing transactions.
- **Book Returns:** Record returned books and update their availability.
- **Borrowing History:** View borrowing and return records.
- **Dashboard:** View library statistics, including total books, available books, students, borrowed books, and overdue books.
- **Change Password:** Allows users to change their account passwords.

## 3. Technologies Used

- Java
- Java Swing (Graphical User Interface)
- MySQL
- JDBC (Java Database Connectivity)
- Maven
- NetBeans IDE
- BCrypt (Password Hashing)

## 4. Project Structure

```text
LibrarySystem/
├── src/
│   └── main/
│       └── java/
│           └── com/librarysystem/
│               ├── controller/
│               ├── dao/
│               ├── database/
│               ├── model/
│               └── view/
├── sql/
│   └── library_system.sql
├── pom.xml
├── .gitignore
└── README.md
```

## 5. Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Create a database named `library_system`.
3. Import the `sql/library_system.sql` file into the database.
4. Configure your MySQL username and password using environment variables.

Required environment variables:

- `LIBRARY_DB_USER`
- `LIBRARY_DB_PASSWORD`

The application uses these variables to establish a database connection.

## 6. Running the Application

1. Install Java and NetBeans IDE.
2. Install and configure MySQL Server.
3. Open the project in NetBeans.
4. Allow Maven to download the required dependencies.
5. Set up the database and environment variables.
6. Run the main class:

`com.librarysystem.LibrarySystem`

7. Register an account and log in to access the system.

## 7. User Roles

**Administrator**
- Full access to manage books and students.
- Manage library records.
- Manage borrowing and return activities.
- Delete borrowing history.

**Librarian**
- View and search library records.
- Perform borrowing and return operations.
- View borrowing history.

## 8. Security

- User passwords are hashed using BCrypt.
- Database credentials are configured through environment variables rather than being stored directly in the source code.
