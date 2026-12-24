# Beyond Class

Beyond Class is a Java Swing desktop application for requesting education, justice and protection assistance. Users submit and track requests. Administrators review them, assign sponsors and update their status.

## Run the project

1. Start **Apache** and **MySQL** in XAMPP.
2. Open [phpMyAdmin](http://localhost/phpmyadmin/) and import `database/beyond_class_db.sql`. It creates `beyond_class_db`, three tables and two demo accounts.
3. Open the **BeyondClass** project in NetBeans with JDK 17 or newer. Press **F6** to run `beyond.Main`.

The MariaDB JDBC driver is included. If your XAMPP settings differ from port `3306`, username `root` and a blank password, update `DatabaseConnection.java`.

| Demo account | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin123!` |
| User | `user` | `User123!` |

Use fictional data for this classroom demo. The application records sponsor assignments and does not transfer money or contact emergency services.

## Java classes

All 13 Java files are in `src/beyond/`. Five classes provide the shared functions used by the eight windows.

| Class | Purpose |
|---|---|
| `Main.java` | Starts the application and provides shared methods for navigation, input validation and table display. |
| `DatabaseConnection.java` | Connects to MariaDB through JDBC and runs SQL queries and updates. |
| `User.java` | Registers users, checks login credentials and stores the signed-in user's details. |
| `Request.java` | Saves and retrieves requests. Users can edit or delete only their own pending requests. |
| `Sponsor.java` | Adds, searches, updates and deletes sponsor records. |

## Swing frames

| Frame | What it does |
|---|---|
| `WelcomeFrame.java` | Shows database connection status and offers login, registration and exit options. |
| `LoginFrame.java` | Checks the selected account type and credentials, then opens the appropriate dashboard. |
| `RegisterFrame.java` | Checks registration details and creates a User account. |
| `UserDashboard.java` | Lists the user's requests, statuses and admin comments. Lets the user start a request or manage pending ones. |
| `RequestFrame.java` | Collects the category, assistance type, district, amount and description for a new or edited request. |
| `AdminDashboard.java` | Shows totals, lists registered accounts and opens the request and sponsor management windows. |
| `ManageRequestsFrame.java` | Lets admins search requests, view details, assign sponsors, change statuses and save comments. |
| `ManageSponsorsFrame.java` | Lets admins manage sponsor contact details, support types and available amounts. |

## How the classes work together

When a user clicks **Submit**, `RequestFrame` validates the fields and calls `Request.save()`. That method uses `DatabaseConnection.update()` to write the record to MariaDB. The user dashboard then reloads the request list.

To edit a window in NetBeans, open its Java file and select **Design**. Keep each `.java` file together with its matching `.form` file.
