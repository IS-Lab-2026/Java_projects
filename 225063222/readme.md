

# Smart Waste Management System (SWMS)

## 1. Project Overview

The Smart Waste Management System (SWMS) is a Java desktop application designed to improve how waste reports and collection activities are managed.

The system allows customers to report waste problems and track their reports, while administrators manage reports, update collection statuses, and monitor waste management activities.

## 2. Main Features

### Customer Features
- User registration and login.
- Customer dashboard.
- Submit waste reports.
- Select waste categories and locations.
- View personal waste reports.
- Filter reports by status.
- View report details.
- Track collection status.
- View collection information.
- Logout functionality.

### Administrator Features
- Secure administrator login.
- View reports submitted by customers.
- Monitor waste management statistics.
- Update report statuses.
- Mark reports as Pending, Scheduled, or Collected.
- Refresh the reports dashboard.

## 3. Technologies Used

- **Programming Language:** Java
- **IDE:** Apache NetBeans
- **Database:** MySQL
- **Database Server:** XAMPP


## 4. System Requirements

- Windows operating system.
- Java Development Kit (JDK).
- Apache NetBeans IDE.
- XAMPP.
- MySQL Connector/J library.

## 5. Database Setup

1. Open XAMPP Control Panel.
2. Start Apache and MySQL.
3. Open phpMyAdmin.
4. Create a database named `swms_db`.
5. Import or create the required database tables, including:
   - `users`
   - `waste_reports`
6. Ensure the database connection details in `DBConnection.java` match your MySQL configuration.

Default connection configuration:

- Database: `swms_db`
- Username: `root`
- Password: Empty (default XAMPP setup)

## 6. How to Run the Application

1. Start Apache and MySQL using XAMPP.
2. Open Apache NetBeans.
3. Open the SWMS project.
4. Make sure the MySQL Connector/J dependency is available.
5. Build the project.
6. Run the application using the `LOGIN.java` class.
7. Register a customer account or log in with an administrator account.

## 7. Project Package Structure

Main package:

`com.mycompany.swms`

Important classes include:

- `LOGIN.java` – Handles user login.
- `HOME.java` – Customer dashboard.
- `REPORTWASTE.java` – Waste report submission.
- `Myreports.java` – Displays customer reports.
- `collection.java` – Displays collection information.
- `ADMIN.java` – Administrator dashboard.
- `logout.java` – Handles logout confirmation.
- `DBConnection.java` – Connects the application to MySQL.
- `Theme.java` – Handles application styling.
additional:How to Run the Application

##  How to Access the System

### Customer Portal
1. Launch the SWMS application.
2. On the login screen, register a new customer account if you do not have one.
3. Enter your username and password.
4. After successful authentication, the system opens the Customer Dashboard.
5. Customers can submit waste reports, view their reports, track collection status, and access collection information.

### Administrator Portal
1. Launch the SWMS application.
2. Enter the administrator username and password on the login screen.
3. The system checks the account role.
4. After successful authentication, the system opens the Administrator Dashboard.
5. Administrators can view customer reports, monitor statistics, and update report statuses.

**Note:** Administrator accounts must be created or configured with the administrator role in the database. Regular customer accounts cannot access administrator functions.

## 8. Security

- User accounts have assigned roles.
- Administrator access is checked before administrative operations.
- Customer reports are retrieved using the logged-in user's ID.
- Password handling is implemented in the login system.

## 9. Project Purpose

The main purpose of SWMS is to make waste reporting and collection management easier, more organized, and more efficient through a computerized system.

## 10. Conclusion

The Smart Waste Management System provides a simple platform for reporting waste problems, monitoring report progress, and managing collection activities. It helps improve communication between customers and waste management administrators.
