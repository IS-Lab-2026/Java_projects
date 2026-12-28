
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

Authenticates students using their registration
number and password.


4. RegisterFrame.java

Registers new students and creates their accounts
using registration numbers as usernames.


5. AdminDashboard.java

Displays equipment statistics and provides access
to administrator management functionalities.


6. StudentDashboard.java

Displays personal loans, borrowing requests,
return deadlines and equipment availability options.


7. EquipmentFrame.java

Allows administrators to add, update, search
and delete eligible equipment records.


8. BorrowersFrame.java

Manages identification and contact information
for students, lecturers and staff members.


9. AccountsFrame.java

Displays registered student accounts and allows
administrators to register students and reset
their passwords.


10. FindFrame.java

Allows students to search available equipment
and submit borrowing requests.


11. MyRequestsFrame.java

Displays personal borrowing requests and allows
students to cancel pending requests.


12. RequestsFrame.java

Allows administrators to approve or reject
borrowing requests and manage reservations.


13. IssueFrame.java

Records equipment lending information, including
the borrower, equipment, issue date and due date.


14. ReturnFrame.java

Records returned equipment and identifies items
requiring maintenance.


15. OverdueFrame.java

Displays overdue equipment, borrower contact
information and the number of days late.


16. ReportsFrame.java

Displays inventory statistics and lending history
according to selected dates.


17. PasswordFrame.java

Allows users to change their passwords and
administrators to reset student passwords.



6. ROLE OF EACH SUPPORTING JAVA CLASS

1. MainApp.java

Starts the application and opens WelcomeFrame.java.


2. Controller.java

Controls window navigation, button actions,
table updates and communication between classes.


3. DBConnection.java

Establishes database connections, executes SQL
commands and manages database transactions.


4. Session.java

Stores authenticated user information and
controls role-based access permissions.


5. InputValidator.java

Validates required fields, telephone numbers
and date information.


6. UserDAO.java

Handles student registration, authentication
and password hashing.


7. EquipmentDAO.java

Handles equipment registration, information updates,
retrieval and deletion of eligible records.


8. BorrowerDAO.java

Handles borrower registration and modification
of borrower information.


9. LoanDAO.java

Manages borrowing requests, approvals, reservations,
equipment issuing and returns.

It prevents two active loans for the same item.

DAO means Data Access Object.



7. HOW JAVA CLASSES WORK TOGETHER

Example: Requesting Equipment

FindFrame.java
Receives the selected equipment.

Controller.java
Processes the button action.

Session.java
Identifies the logged-in student.

LoanDAO.java
Checks equipment availability and creates a request.

DBConnection.java
Executes the database command.

MariaDB
Stores the borrowing request.

MyRequestsFrame.java
Displays the request and its current status.



8. DATABASE STRUCTURE


Database Name: celts_db

The database contains five tables and one view.

1. users

Stores usernames, password hashes and account roles.

2. borrowers

Stores registration numbers, full names,
departments, telephone numbers and borrower types.

3. equipment

Stores equipment codes, names, categories,
conditions and maintenance information.

4. requests

Stores borrowing requests and approval statuses.

5. loans

Stores equipment lending information, issue dates,
expected return dates and actual return dates.

6. inventory (View)

Automatically determines equipment availability.





9. SYSTEM STATUSES


EQUIPMENT STATUS

Available   : Ready for borrowing.
Reserved    : Approved for a specific student.
Borrowed    : Issued to a borrower.
Maintenance : Temporarily unavailable for repair.


REQUEST STATUS

Pending     : Waiting for approval.
Approved    : Request accepted.
Rejected    : Request declined.
Issued      : Equipment given to the borrower.
Cancelled   : Request cancelled by the student.


LOAN STATUS

Borrowed    : Equipment is currently on loan.
Overdue     : Expected return date has passed.
Returned    : Equipment has been returned.



10. PROJECT CONFIGURATION FILES

celts_db.sql

Creates the database, tables, inventory view,
default administrator and 50 equipment records.

database.properties

Contains database connection settings.

mariadb.jar

Provides the JDBC driver for database communication.

build.xml

Contains Ant project build instructions.

.form files

Contain graphical design information editable
using NetBeans drag-and-drop GUI Builder.


