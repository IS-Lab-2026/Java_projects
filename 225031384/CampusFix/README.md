# CampusFix MariaDB

CampusFix is a Java Swing desktop app for reporting and tracking university maintenance faults. This Java with Ant project includes MariaDB Connector/J and nine NetBeans GUI Builder forms.




The connection uses `127.0.0.1:3306`, the `campusfix_db` database, and a blank database password. The default database username is `campusfix_app`. If your successful connection test used XAMPP's `root` account, change the default username in `DatabaseConnection.java` to `root`. If your MySQL port differs from 3306, change it in that file's JDBC URL.

The setup SQL creates the database and table if they are missing. It leaves any existing ticket data and database-account password as they are.

## Database status

The status bar at the bottom of the window checks the database in the background. If it shows **Database disconnected**, start MySQL in XAMPP and click **Refresh** to check again immediately. CampusFix also checks automatically while it is open.

## Default CampusFix logins

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `Admin123!` |
| Student | `student01` | `Student01!` |
| Student | `student02` | `Student02!` |

Student accounts can report faults and see their own tickets. The admin can view all tickets, assign technicians, update statuses, and close repairs. Reports and updates are stored in MariaDB and survive closing the app.

## Edit the designs

Under **Source Packages → campusfix**, open a panel such as `WelcomePanel.java` and choose **Design** to move components or add new ones from the Palette. Keep the matching `.java` and `.form` files together.

| Screen | Java form |
| --- | --- |
| Welcome | `WelcomePanel.java` |
| Role login | `LoginPanel.java` |
| Admin dashboard | `AdminDashboardPanel.java` |
| Student dashboard | `StudentDashboardPanel.java` |
| Report a fault | `ReportFaultPanel.java` |
| Assign or update | `AssignmentPanel.java` |
| Close a ticket | `CloseTicketPanel.java` |
| Ticket details | `TicketDetailsPanel.java` |
| Database status bar | `DatabaseStatusPanel.java` |

The project also builds with `ant clean jar`. To run the packaged app, use `java -jar dist/CampusFix.jar` and keep its `dist/lib` folder alongside it.
