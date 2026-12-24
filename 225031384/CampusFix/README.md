      REG NO: 225031384
      CAMPUSFIX
      UNIVERSITY FACILITY & ICT MAINTENANCE
                    PROJECT SUMMARY


1. PROJECT OVERVIEW

CampusFix is a Java desktop application designed to
manage university facility and ICT maintenance faults.

Students can report faults and track their progress,
while administrators manage reported faults, assign
technicians, update ticket statuses and record repair
costs.

Project Name   : CampusFix
Package Name   : campusfix
Main Class     : CampusFix.java
Database Name  : campusfix_db
Database Port  : 3306
IDE            : NetBeans
Language       : Java
Java Version   : JDK 17
Build Tool     : Ant

The project contains 17 Java files:

- 1 main JFrame class
- 9 JPanel forms
- 7 supporting Java files

The application uses one main JFrame containing
different JPanel forms for navigation and operations.



2. TECHNOLOGIES USED

Java        : Implements application logic.

Java Swing  : Creates graphical user interfaces.

JFrame      : Creates the main application window.

JPanel      : Organizes different application screens.

NetBeans    : Develops and designs the application.

MariaDB     : Stores maintenance ticket information.

XAMPP       : Runs the local database server.

phpMyAdmin  : Manages database tables.

JDBC        : Connects Java to the database.

SQL         : Manages database records.

Ant         : Compiles and builds the project.


========================================================
3. USER ACCOUNTS AND RESPONSIBILITIES
========================================================

ADMINISTRATOR ACCOUNT

Username : admin
Password : Admin123!

Responsibilities:

- Login
- View all reported faults
- Report new faults
- View ticket statistics
- Search and filter tickets
- View ticket details
- Assign technicians
- Update ticket statuses
- Close resolved tickets
- Record replacement costs
- Logout


STUDENT ACCOUNT 1

Username : student01
Password : Student01!


STUDENT ACCOUNT 2

Username : student02
Password : Student02!

Student responsibilities:

- Login
- Report maintenance faults
- View personal tickets
- View ticket details
- Track ticket status
- Logout

The default accounts are defined in TicketManager.java.

Students can only view tickets they have reported.
Administrators can access all tickets.


========================================================
4. GENERAL SYSTEM WORKFLOW
========================================================

1. The application starts from CampusFix.java.

2. CampusFixFrame.java creates the main window.

3. WelcomePanel.java displays the available login
   options.

4. The user selects Admin Login or Student Login.

5. LoginPanel.java receives the username and password.

6. TicketManager.java verifies the credentials and role.

7. If the credentials are incorrect, an error appears.

8. If the credentials are correct, the corresponding
   dashboard opens.

9. The student reports a maintenance fault.

10. The system validates the entered information.

11. The fault is saved into the database with
    Open status.

12. The administrator views the reported fault.

13. The administrator assigns a technician and
    changes the status to In Progress.

14. After repair, the administrator records the
    replacement cost and marks the ticket Resolved.

15. The student checks the updated ticket status.

16. The user logs out and returns to the Welcome page.


========================================================
5. PROJECT STRUCTURE
========================================================

MAIN JFRAME

1. CampusFixFrame.java


JPANEL FORMS

2. WelcomePanel.java
3. LoginPanel.java
4. StudentDashboardPanel.java
5. AdminDashboardPanel.java
6. ReportFaultPanel.java
7. AssignmentPanel.java
8. CloseTicketPanel.java
9. TicketDetailsPanel.java
10. DatabaseStatusPanel.java


SUPPORTING JAVA FILES

11. CampusFix.java
12. DatabaseConnection.java
13. FaultTicket.java
14. TicketManager.java
15. TicketStatus.java
16. TicketStore.java
17. TicketTable.java


========================================================
6. EXPLANATION OF MAIN JFRAME AND JPANELS
========================================================

--------------------------------------------------------
6.1 CampusFixFrame.java
--------------------------------------------------------

Purpose:

CampusFixFrame.java is the main application window.
It controls navigation, connects buttons to methods
and coordinates different JPanel forms.

IMPORTANT METHODS

showWelcome()

Displays the Welcome panel.

showLogin()

Displays the login panel according to the selected
account role.

signIn()

Retrieves and verifies login credentials.

showAdminDashboard()

Displays administrator functionalities and statistics.

showStudentDashboard()

Displays the student's personal tickets.

showReport()

Opens the fault reporting form.

showDetails()

Displays complete information about a selected ticket.

showAssignment()

Opens the technician assignment form.

showClose()

Opens the ticket resolution form.

showDialog()

Displays an operation form inside a dialog window.

showPage()

Changes the displayed application panel.

bindSelection()

Controls available buttons according to the
selected ticket.

count()

Counts tickets belonging to a particular status.

formatDate()

Converts date and time information into a readable
format.

error()

Displays error messages.

dispose()

Closes the main application window and releases
its resources.

CampusFixFrame.java connects the graphical interface
with the supporting Java classes.


--------------------------------------------------------
6.2 WelcomePanel.java
--------------------------------------------------------

Purpose:

WelcomePanel.java displays the starting page of
the application.

BUTTONS

Login as Admin
Opens the administrator login page.

Login as Student
Opens the student login page.

Exit
Closes the application.

IMPORTANT CODE

showLogin(TicketManager.Role.ADMIN);

Opens administrator login.


showLogin(TicketManager.Role.STUDENT);

Opens student login.


dispose();

Closes the application window.

WORKFLOW

WelcomePanel.java
    -> Select account type
    -> LoginPanel.java
    -> Authentication
    -> Corresponding dashboard


--------------------------------------------------------
6.3 LoginPanel.java
--------------------------------------------------------

Purpose:

LoginPanel.java allows administrators and students
to authenticate before accessing the system.

INPUT FIELDS

- Username
- Password

BUTTONS

Sign In
Verifies the entered credentials.

Back
Returns to the Welcome page.

IMPORTANT METHODS

signIn()

Processes the login information through
CampusFixFrame.java.

TicketManager.login()

Checks the username, password and account role.

IMPORTANT CODE

usernameField.getText();

Retrieves the entered username.

passwordField.getPassword();

Retrieves the entered password.

manager.login(role, username, password);

Validates the entered account information.

WORKFLOW

Enter username and password
    -> Select Sign In
    -> Check credentials
    -> Verify account role
    -> Open corresponding dashboard

Successful administrator login opens:

AdminDashboardPanel.java

Successful student login opens:

StudentDashboardPanel.java


--------------------------------------------------------
6.4 StudentDashboardPanel.java
--------------------------------------------------------

Purpose:

StudentDashboardPanel.java allows students to report
maintenance faults and track their personal tickets.

INFORMATION DISPLAYED

- Logged-in student
- Ticket information
- Reported faults
- Ticket status

BUTTONS

Report a Fault
Opens ReportFaultPanel.java.

View Details
Displays complete information about the selected
personal ticket.

Back
Returns to the student login page.

Logout
Returns to the Welcome page.

IMPORTANT METHODS

showStudentDashboard()

Loads the student's dashboard.

manager.username()

Retrieves the logged-in username.

manager.visibleTickets()

Retrieves tickets belonging to the logged-in student.

showDetails()

Displays the selected ticket details.

IMPORTANT RULES

- Students can report new faults.
- Students can view their own tickets.
- Students cannot assign technicians.
- Students cannot update ticket statuses.
- Students cannot close tickets.
- Students cannot view other students' tickets.


--------------------------------------------------------
6.5 AdminDashboardPanel.java
--------------------------------------------------------

Purpose:

AdminDashboardPanel.java allows administrators to
monitor and manage university maintenance tickets.

INFORMATION DISPLAYED

- Total tickets
- Open tickets
- In Progress tickets
- Resolved tickets
- Reported fault information
- Assigned technicians

BUTTONS AND CONTROLS

Report a Fault
Allows the administrator to report a new fault.

Search
Finds matching maintenance tickets.

Status Filter
Filters tickets according to their current status.

Clear
Clears search information and resets filtering.

View Details
Displays complete information about a ticket.

Assign / Update
Assigns a technician or updates ticket status.

Close Ticket
Opens the ticket resolution form.

Back
Returns to the administrator login page.

Logout
Returns to the Welcome page.

IMPORTANT METHODS

showAdminDashboard()

Loads administrator information and ticket records.

manager.visibleTickets()

Retrieves all maintenance tickets.

count()

Calculates the number of tickets according to status.

matches()

Checks whether a ticket matches the search and
status filter.

showAssignment()

Opens the technician assignment form.

showClose()

Opens the ticket resolution form.

EXAMPLE OF DASHBOARD STATISTICS

Total Tickets       : 20
Open Tickets        : 8
In Progress Tickets : 5
Resolved Tickets    : 7

Total Tickets = Open + In Progress + Resolved

Total Tickets = 8 + 5 + 7

Total Tickets = 20


--------------------------------------------------------
6.6 ReportFaultPanel.java
--------------------------------------------------------

Purpose:

ReportFaultPanel.java allows students and
administrators to report maintenance faults.

INPUT FIELDS

- Building / Room
- Category
- Urgency
- Description

FAULT CATEGORIES

1. Computer / ICT
2. Electrical
3. Furniture
4. Plumbing
5. Building
6. Other

URGENCY LEVELS

1. Low
2. Medium
3. High
4. Critical

BUTTONS

Submit Fault
Validates and saves the maintenance fault.

Back
Closes the reporting form and returns to the
previous dashboard.

IMPORTANT METHODS

showReport()

Opens the reporting form.

manager.report()

Validates the fault information and prepares
a new maintenance ticket.

store.insert()

Inserts the reported fault into the database.

WORKFLOW

Enter building or room
    -> Select fault category
    -> Select urgency level
    -> Enter fault description
    -> Click Submit Fault
    -> Validate information
    -> Identify logged-in user
    -> Generate reporting time
    -> Save ticket into database
    -> Display Open status
    -> Refresh dashboard

EXAMPLE

Ticket ID   : CF-001
Reported by : student01
Location    : Computer Lab 1
Category    : Computer / ICT
Urgency     : High
Description : Computer is not turning on.
Status      : Open

The system automatically assigns the logged-in
username and reporting time.


--------------------------------------------------------
6.7 AssignmentPanel.java
--------------------------------------------------------

Purpose:

AssignmentPanel.java allows the administrator to
assign a technician and update a ticket's status.

INPUT INFORMATION

- Selected ticket
- Technician name
- Ticket status

AVAILABLE STATUSES

- Open
- In Progress

BUTTONS

Save Changes
Saves technician and status information.

Back
Returns to the administrator dashboard without
saving changes.

IMPORTANT METHODS

showAssignment()

Displays the selected ticket and current technician.

manager.assignAndUpdate()

Checks administrator permission and validates
the selected status.

store.assign()

Updates technician and status information in
the database.

WORKFLOW

Select a ticket
    -> Click Assign / Update
    -> Enter technician name
    -> Select ticket status
    -> Click Save Changes
    -> Execute UPDATE command
    -> Refresh ticket records

EXAMPLE

Ticket ID       : CF-001
Technician      : John
Previous status : Open
New status      : In Progress

The student can now see that the reported fault
is being handled.

Resolved tickets cannot be assigned or updated again.


--------------------------------------------------------
6.8 CloseTicketPanel.java
--------------------------------------------------------

Purpose:

CloseTicketPanel.java allows administrators to mark
a maintenance ticket as resolved after repair.

INPUT INFORMATION

- Selected ticket
- Replacement cost

BUTTONS

Mark Resolved
Saves the replacement cost, resolution time and
Resolved status.

Back
Returns to the previous dashboard.

IMPORTANT METHODS

showClose()

Opens the ticket resolution form.

manager.resolve()

Validates the administrator permission and
replacement cost.

store.resolve()

Updates the ticket status, resolution time and
replacement cost in the database.

VALIDATION RULES

- Replacement cost cannot be negative.
- Replacement cost supports up to two decimal places.
- Enter zero when no parts were replaced.
- Resolution time cannot be earlier than report time.
- A resolved ticket cannot be closed again.

EXAMPLE

Ticket ID        : CF-001
Technician       : John
Previous status  : In Progress
Replacement cost : 15,000
New status       : Resolved

WORKFLOW

Select active ticket
    -> Click Close Ticket
    -> Enter replacement cost
    -> Click Mark Resolved
    -> Validate cost
    -> Record resolution time
    -> Change status to Resolved
    -> Update database
    -> Refresh dashboard


--------------------------------------------------------
6.9 TicketDetailsPanel.java
--------------------------------------------------------

Purpose:

TicketDetailsPanel.java displays detailed information
about a selected maintenance ticket.

INFORMATION DISPLAYED

- Ticket ID
- Building or room
- Category
- Urgency
- Description
- Status
- Reporting time
- Resolution information when available

Administrators can also access management information
such as the reporter and repair-related details.

BUTTON

Back
Closes the details window and returns to the
previous dashboard.

IMPORTANT METHODS

showDetails()

Retrieves and displays selected ticket information.

formatDate()

Converts stored timestamps into readable dates
and times.

TicketTable.selected()

Retrieves the selected FaultTicket object.

RESOLUTION TIME CALCULATION

Resolution Time = Resolved Time - Reported Time

Example:

Reported time : 08:00 AM
Resolved time : 11:00 AM

Resolution time = 3 hours


--------------------------------------------------------
6.10 DatabaseStatusPanel.java
--------------------------------------------------------

Purpose:

DatabaseStatusPanel.java displays database connection
information at the bottom of the application window.

DATABASE STATUS

Checking database connection
The application is checking database availability.

Database connected
The application can communicate with MariaDB.

Database disconnected
The application cannot establish a database connection.

BUTTON

Refresh
Checks the database connection again.

The application also checks the database connection
automatically in the background.

WORKFLOW

Start application
    -> Check database connection
    -> Display connection status
    -> Detect connection changes
    -> Refresh connection status



7. SUPPORTING JAVA CLASSES


--------------------------------------------------------
7.1 CampusFix.java
--------------------------------------------------------

Purpose:

CampusFix.java is the starting class of the application.

IMPORTANT METHOD

main()

Starts the Java application and opens the main
CampusFixFrame window.

RESPONSIBILITIES

- Starts the application.
- Initializes the graphical interface.
- Opens CampusFixFrame.java.

WORKFLOW

CampusFix.java
    -> CampusFixFrame.java
    -> WelcomePanel.java


--------------------------------------------------------
7.2 DatabaseConnection.java
--------------------------------------------------------

Purpose:

DatabaseConnection.java establishes communication
between Java and MariaDB using JDBC.

DATABASE CONFIGURATION

Database Name : campusfix_db
Server        : 127.0.0.1
Port          : 3306
Username      : campusfix_app
Password      : Empty

IMPORTANT METHOD

open()

Establishes and returns a database connection.

IMPORTANT CODE

DatabaseConnection.open();

Creates a database connection.

DriverManager.getConnection();

Establishes communication with MariaDB using
the connection URL and database credentials.

IMPORTANT JDBC COMMANDS

Connection
Represents a database connection.

PreparedStatement
Executes parameterized SQL commands.

ResultSet
Holds retrieved database records.

executeQuery()
Executes SELECT queries.

executeUpdate()
Executes INSERT and UPDATE commands.

SQLException
Represents database-related errors.

The database account is separate from the Admin
and Student application login accounts.


--------------------------------------------------------
7.3 FaultTicket.java
--------------------------------------------------------

Purpose:

FaultTicket.java represents an individual maintenance
ticket and stores its information.

IMPORTANT ATTRIBUTES

id              Unique ticket identifier
reporter        Person who reported the fault
location        Building or room
category        Type of maintenance fault
urgency         Priority level
description     Fault explanation
reportedAt      Reporting date and time
technician      Assigned technician
status          Current ticket status
resolvedAt      Resolution date and time
replacementCost Cost of replaced parts

IMPORTANT METHODS

withAssignment()

Creates an updated ticket representation containing
the technician and selected status.

resolved()

Creates a resolved ticket representation containing
the completion time and replacement cost.

EXAMPLE

Ticket ID        : CF-001
Reporter         : student01
Location         : Computer Lab 1
Category         : Computer / ICT
Urgency          : High
Status           : In Progress
Technician       : John

FaultTicket.java transfers ticket information
between the database and graphical interface.


--------------------------------------------------------
7.4 TicketManager.java
--------------------------------------------------------

Purpose:

TicketManager.java manages application logic,
authentication, permissions and maintenance operations.

It connects the graphical interface with TicketStore.

IMPORTANT METHODS

login()

Checks the username, password and selected role
against the default accounts.

logout()

Clears the current authenticated account.

username()

Returns the logged-in username.

report()

Validates fault information and creates a new ticket.

visibleTickets()

Returns tickets according to the current user role.

Administrators receive all tickets.
Students receive their own tickets.

assignAndUpdate()

Assigns technicians and updates ticket statuses.

resolve()

Validates replacement cost and marks a ticket
as resolved.

activeTicket()

Checks whether the current user is an administrator
and whether a ticket is still active.

requireAccount()

Checks whether a user is logged in.

required()

Checks whether a required input field contains
valid information.

IMPORTANT CODE

private final TicketStore store = new TicketStore();

Creates a TicketStore object for database operations.

DEFAULT ACCOUNTS

The default accounts are stored in:

DEMO_ACCOUNTS

Inside TicketManager.java.

This class controls the main application business
rules and user permissions.


--------------------------------------------------------
7.5 TicketStatus.java
--------------------------------------------------------

Purpose:

TicketStatus.java defines the available maintenance
ticket statuses using an enumeration.

IMPORTANT CODE

public enum TicketStatus {

    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

}

OPEN

A fault has been reported and is waiting for action.

IN_PROGRESS

Maintenance work is being handled.

RESOLVED

The maintenance fault has been completed.

IMPORTANT METHOD

toString()

Returns a readable status name for display.

TYPICAL STATUS WORKFLOW

Open
    -> In Progress
    -> Resolved

An administrator can also resolve an open ticket
directly when the repair is already completed.


--------------------------------------------------------
7.6 TicketStore.java
--------------------------------------------------------

Purpose:

TicketStore.java manages SQL operations related
to maintenance tickets.

It communicates with DatabaseConnection.java
to access MariaDB.

IMPORTANT METHODS

insert()

Inserts a new maintenance ticket into the database.

list()

Retrieves all tickets or filters tickets according
to the reporter.

find()

Retrieves a specific ticket using its ID.

assign()

Updates the assigned technician and ticket status.

resolve()

Updates the resolution time, replacement cost
and ticket status.

read()

Converts a database record into a FaultTicket object.

displayId()

Formats numerical ticket IDs for display.

EXAMPLE

Database ID : 1
Displayed ID: CF-001

Database ID : 25
Displayed ID: CF-025

Database ID : 100
Displayed ID: CF-100

IMPORTANT CODE

String.format(Locale.ROOT, "CF-%03d", id);

Formats a ticket ID using the CF prefix and
at least three numerical digits.


--------------------------------------------------------
7.7 TicketTable.java
--------------------------------------------------------

Purpose:

TicketTable.java manages the display of maintenance
tickets inside JTable components.

RESPONSIBILITIES

- Displays maintenance ticket records.
- Manages table columns.
- Retrieves selected tickets.
- Displays readable technician information.
- Provides different table views for administrators
  and students.

IMPORTANT METHODS

show()

Displays a list of maintenance tickets.

selected()

Returns the selected FaultTicket object.

technician()

Formats technician information for display.

getColumnName()

Returns a table column heading.

getRowCount()

Returns the number of displayed records.

getColumnCount()

Returns the number of table columns.

getValueAt()

Returns information for a particular row and column.



8. HOW ALL JAVA CLASSES WORK TOGETHER


EXAMPLE 1: USER AUTHENTICATION

CampusFix.java
Starts the application.

CampusFixFrame.java
Controls application navigation.

WelcomePanel.java
Receives the selected user role.

LoginPanel.java
Receives username and password.

TicketManager.java
Verifies the credentials and stores the current account.

AdminDashboardPanel.java or StudentDashboardPanel.java
Displays the authorized functionalities.


EXAMPLE 2: REPORTING A FAULT

StudentDashboardPanel.java
Opens the fault reporting form.

ReportFaultPanel.java
Receives fault information.

CampusFixFrame.java
Connects the Submit Fault button to the operation.

TicketManager.java
Validates information and identifies the reporter.

TicketStore.java
Prepares and executes the INSERT command.

DatabaseConnection.java
Establishes the database connection.

MariaDB
Stores the maintenance ticket.

FaultTicket.java
Represents the recorded fault information.

TicketTable.java
Displays updated ticket records.


EXAMPLE 3: ASSIGNING A TECHNICIAN

AdminDashboardPanel.java
Displays available maintenance tickets.

AssignmentPanel.java
Receives technician and status information.

TicketManager.java
Validates administrator permissions.

TicketStore.java
Executes the UPDATE command.

MariaDB
Stores the technician and new status.

TicketTable.java
Displays the updated information.


EXAMPLE 4: CLOSING A TICKET

AdminDashboardPanel.java
Allows selection of an active maintenance ticket.

CloseTicketPanel.java
Receives the replacement cost.

TicketManager.java
Validates the cost and generates resolution time.

TicketStore.java
Updates the ticket in MariaDB.

TicketStatus.java
Provides the Resolved status.

TicketDetailsPanel.java
Displays completed maintenance information.


========================================================
9. DATABASE STRUCTURE
========================================================

Database Name: campusfix_db

The application contains one main database table:

fault_tickets

TABLE COLUMNS

id
Unique identification number for each ticket.

reporter
Username of the person who reported the fault.

location
Building or room where the fault occurred.

category
Type of maintenance fault.

urgency
Priority level of the reported fault.

description
Detailed explanation of the fault.

reported_ms
Time when the maintenance fault was reported.

technician
Name of the assigned technician.

status
Current maintenance ticket status.

resolved_ms
Time when the maintenance ticket was resolved.

replacement_cost
Cost of replacement parts used during repair.


DATABASE DATA TYPES

BIGINT
Stores large integer values and timestamps.

VARCHAR
Stores text information with a maximum length.

TEXT
Stores detailed fault descriptions.

ENUM
Restricts status to predefined values.

DECIMAL(14,2)
Stores replacement costs with two decimal places.


DATABASE CONSTRAINTS

PRIMARY KEY
Uniquely identifies each ticket.

AUTO_INCREMENT
Automatically generates ticket identification numbers.

NOT NULL
Prevents missing required values.

DEFAULT
Provides an initial value.

INDEX
Improves retrieval of tickets by reporter and ID.


IMPORTANT NOTE

Administrator and student accounts are stored in
TicketManager.java.

Maintenance ticket information is stored in
the fault_tickets database table.



10. MEANING OF REPORTED_MS AND RESOLVED_MS

MS means milliseconds.

reported_ms

Stores the date and time when a fault is submitted.

resolved_ms

Stores the date and time when a ticket is resolved.

These values represent milliseconds since
1 January 1970 at 00:00 UTC.

1 second = 1,000 milliseconds

1 minute = 60,000 milliseconds

1 hour   = 3,600,000 milliseconds

RESOLUTION TIME CALCULATION

Resolution Time = resolved_ms - reported_ms

EXAMPLE

Reported time : 08:00 AM
Resolved time : 11:00 AM

Resolution Time = 3 hours

3 x 60 x 60 x 1000

Resolution Time = 10,800,000 milliseconds

A ticket that has not been resolved has a NULL
resolved_ms value.




13. JAVA SWING COMPONENTS

JFrame
Creates the main application window.

JPanel
Organizes graphical screens and components.

JButton
Performs actions when clicked.

JLabel
Displays text and information.

JTextField
Receives text input.

JPasswordField
Receives masked passwords.

JTextArea
Receives detailed fault descriptions.

JTable
Displays maintenance ticket records.

JComboBox
Provides category, urgency and status selections.

JScrollPane
Provides scrolling.

JOptionPane
Displays messages and error notifications.

JDialog
Displays secondary operation windows.

TableModel
Manages table rows, columns and displayed information.




15. PROJECT CONFIGURATION FILES


database-setup.sql

Contains SQL commands for creating the database,
fault_tickets table and database account.


DatabaseConnection.java

Contains database connection settings.


mariadb-java-client-4.0.0.jar

Contains the MariaDB JDBC driver required for
communication between Java and MariaDB.


build.xml

Contains Ant project build instructions.


project.properties

Contains project configuration, Java version,
library references and main class settings.


.form files

Contain graphical design information generated
by NetBeans GUI Builder.

The nine JPanel forms have matching .form files.

They can be edited using the NetBeans Design tab
and drag-and-drop components.

