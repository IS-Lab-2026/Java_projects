
CAMPUS EQUIPMENT LENDING AND TRACKING SYSTEM
                         CELTS
                    PROJECT SUMMARY

1. PROJECT OVERVIEW

CELTS is a Java desktop application designed to manage
university equipment, borrowers, lending transactions,
returns and overdue equipment.

Students request equipment and track their personal
loans, while administrators manage inventory, approve
requests, issue equipment and record returns.

Project Name   : CELTS
Package Name   : celts
Main Class     : MainApp.java
Database Name  : celts_db
Database Port  : 3306
IDE            : NetBeans
Language       : Java 17
Database       : MariaDB
Build Tool     : Ant

The project contains 26 Java files:

- 17 JFrame classes
- 9 supporting Java classes



2. TECHNOLOGIES USED

Java       : Implements application logic.

Java Swing : Creates graphical user interfaces.

NetBeans   : Develops and designs the application.

MariaDB    : Stores application information.

XAMPP      : Runs the database server.

JDBC       : Connects Java to the database.

SQL        : Manages database records.

Ant        : Compiles and builds the project.



3. USER ACCOUNTS


ADMINISTRATOR

Username : admin
Password : Admin123!

Responsibilities:

- Manage equipment and borrowers.
- Manage student accounts.
- Approve or reject borrowing requests.
- Issue equipment and record returns.
- Monitor overdue loans.
- View reports and inventory statistics.


STUDENT

Students register using:

- Registration number
- Full name
- Department
- Telephone number
- Password
- Confirm password

The registration number automatically becomes
the student's login username.

Responsibilities:

- Search available equipment.
- Request equipment.
- Track personal borrowing requests.
- View personal loans and return deadlines.
- Cancel pending requests.
- Change password and logout.



4. SYSTEM WORKFLOW


1. MainApp.java starts the application.

2. The user selects an account type and logs in.

3. The system verifies credentials and permissions.

4. The student searches and requests equipment.

5. The administrator approves or rejects the request.

6. Approved equipment becomes reserved.

7. The administrator issues equipment and records
   the expected return date.

8. The system automatically identifies overdue loans.

9. The administrator records equipment returns.

10. Equipment becomes available again or enters
    maintenance.



5. ROLE OF EACH JFRAME CLASS


1. WelcomeFrame.java

Displays administrator login, student login,
registration and exit options.


2. AdminLoginFrame.java

Authenticates administrators using their username
and password.


3. StudentLoginFrame.java

Authenticates students using their
