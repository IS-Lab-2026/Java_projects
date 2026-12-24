                     BEYOND CLASS
                    PROJECT SUMMARY


1. PROJECT OVERVIEW


Beyond Class is a Java desktop application designed
to manage requests for education, justice and
protection assistance.

Users can register, submit assistance requests and
track their progress. Administrators review requests,
manage sponsors and update request statuses.

Project Name   : BeyondClass

Package Name   : beyond

Main Class     : Main.java

Database Name  : beyond_class_db

Database Port  : 3306

IDE            : NetBeans

Language       : Java

Java Version   : JDK 17

The project contains 13 Java files:

- 8 JFrame classes
- 5 supporting Java classes



2. TECHNOLOGIES USED


Java        : Implements application logic.

Java Swing  : Creates graphical user interfaces.

JFrame      : Creates application windows.

NetBeans    : Develops and runs Java applications.

MariaDB     : Stores application information.

XAMPP       : Runs the local database server.

phpMyAdmin  : Manages database tables.

JDBC        : Connects Java to the database.

SQL         : Manages database records.



3. USER ACCOUNTS AND RESPONSIBILITIES


ADMINISTRATOR

Username : admin

Password : Admin123!

Responsibilities:

- Login
- View registered users
- View request statistics
- Manage assistance requests
- Approve requests
- Reject requests
- Complete requests
- Assign sponsors
- Add administrator comments
- Manage sponsors
- Logout


USER

Username : user
Password : User123!

Responsibilities:

- Register an account
- Login
- Submit assistance requests
- View personal requests
- Edit pending requests
- Delete pending requests
- Track request status
- View administrator comments
- Logout





4. GENERAL SYSTEM WORKFLOW


1. The application starts from Main.java.

2. Main.java opens WelcomeFrame.java.

3. The user selects Admin Login, User Login
   or Register.

4. A new user registers an account through
   RegisterFrame.java.

5. LoginFrame.java receives the username and password.

6. User.java verifies the credentials and role
   using the database.

7. If credentials are incorrect, an error appears.

8. If credentials are correct, the corresponding
   dashboard opens.

9. The user submits an assistance request.

10. The request is saved with Pending status.

11. The administrator reviews the request.

12. The administrator assigns a sponsor when needed.

13. The administrator updates the request status
    and provides comments.

14. The user checks the updated request information.

15. The user logs out and returns to the Welcome page.



5. EXPLANATION OF ALL JFRAME CLASSES

--------------------------------------------------------
5.1 WelcomeFrame.java
--------------------------------------------------------

Purpose:

WelcomeFrame.java is the starting window of the
application. It provides access to login and
registration functionalities.

BUTTONS

Login as Admin
Opens the administrator login page.

Login as User
Opens the normal user login page.

Register
Opens the registration form.

Refresh
Checks the database connection again.

Exit
Terminates the application.

IMPORTANT FUNCTIONALITIES

- Displays the application welcome page.
- Displays database connection status.
- Allows the user to select an account type.
- Provides access to registration.
- Allows the user to exit the application.

WORKFLOW

WelcomeFrame.java
    -> Select account type
    -> LoginFrame.java
    -> Authentication
    -> Corresponding dashboard


--------------------------------------------------------
5.2 LoginFrame.java
--------------------------------------------------------

Purpose:

LoginFrame.java authenticates administrators and
normal users before accessing the application.

INPUT FIELDS

- Username
- Password

BUTTONS

Login
Verifies the entered credentials.

Clear
Clears the entered information.

Back
Returns to the Welcome page.

IMPORTANT METHOD

User.login()

Checks the username, password and selected role
against database records.

WORKFLOW

Enter username and password
    -> Validate information
    -> Call User.login()
    -> Check database records
    -> Verify credentials and role
    -> Open corresponding dashboard

ADMIN LOGIN

Opens AdminDashboard.java.

USER LOGIN

Opens UserDashboard.java.


--------------------------------------------------------
5.3 RegisterFrame.java
--------------------------------------------------------

Purpose:

RegisterFrame.java allows new users to create
personal accounts.

REGISTRATION INFORMATION

- Full name
- Phone number
- District
- Username
- Password

BUTTONS

Register
Creates a new user account.

Clear
Clears registration fields.

Back
Returns to the previous page.

IMPORTANT METHOD

User.register()

Validates registration information and creates
a new account in the users table.

WORKFLOW

Enter personal information
    -> Validate required fields
    -> Validate phone number
    -> Prepare password hash
    -> Execute INSERT command
    -> Save user account
    -> Allow the user to login

New registrations receive the User role.


--------------------------------------------------------
5.4 UserDashboard.java
--------------------------------------------------------

Purpose:

UserDashboard.java allows authenticated users to
manage and track their personal assistance requests.

INFORMATION DISPLAYED

- Request ID
- Assistance category
- Assistance type
- Request status

BUTTONS

New Request
Opens RequestFrame.java to submit a new request.

Edit
Allows modification of a pending request.

Delete
Removes a pending request after confirmation.

View Details
Displays complete request information, including
administrator comments and request date.

Refresh
Retrieves updated personal requests.

Logout
Returns to the Welcome page.

IMPORTANT METHODS

Request.mine()

Retrieves requests belonging to the logged-in user.

Request.details()

Retrieves detailed information about a selected
personal request.

Request.delete()

Deletes an eligible pending request.

IMPORTANT RULES

- Users can access their own requests.
- Users can edit only pending requests.
- Users can delete only pending requests.
- Approved, completed and rejected requests cannot
  be modified or deleted by normal users.


--------------------------------------------------------
5.5 RequestFrame.java
--------------------------------------------------------

Purpose:

RequestFrame.java allows users to submit new
assistance requests or update pending requests.

INPUT FIELDS

- Category
- Assistance type
- District
- Requested amount
- Description

ASSISTANCE CATEGORIES

1. EDUCATION

   - Registration Fees
   - School Materials
   - Hostel Fees
   - Mentorship

2. JUSTICE AND PROTECTION

   - Legal Aid
   - Medical Assistance
   - Protection Assistance

BUTTONS

Submit
Saves a new assistance request.

Update
Saves changes to an existing pending request.

Clear
Clears the input fields.

Back
Returns to the User Dashboard.

IMPORTANT METHOD

Request.save()

Inserts a new request or updates an existing
pending request.

WORKFLOW

Select category
    -> Select assistance type
    -> Enter district
    -> Enter requested amount
    -> Enter description
    -> Validate information
    -> Click Submit
    -> Save request into database
    -> Display Pending status

EXAMPLE

Category        : Education
Assistance type : School Materials
District        : Huye
Amount          : 50,000 RWF
Description     : Request for school materials
Status          : Pending

When a pending request is edited, its previous
sponsor assignment and administrator comment
are cleared.


--------------------------------------------------------
5.6 AdminDashboard.java
--------------------------------------------------------

Purpose:

AdminDashboard.java provides administrators with
system statistics and management functionalities.

INFORMATION DISPLAYED

- Request statistics
- Pending requests
- Approved requests
- Registered account information

BUTTONS

Manage Requests
Opens ManageRequestsFrame.java.

Manage Sponsors
Opens ManageSponsorsFrame.java.

View Users
Displays registered user accounts.

Refresh
Retrieves updated system statistics.

Logout
Ends administrator access and returns to Welcome.

WORKFLOW

Administrator login
    -> Open Admin Dashboard
    -> Retrieve database statistics
    -> Display request information
    -> Select management operation


--------------------------------------------------------
5.7 ManageRequestsFrame.java
--------------------------------------------------------

Purpose:

ManageRequestsFrame.java allows administrators
to review, manage and update assistance requests.

INFORMATION DISPLAYED

- Request information
- Applicant information
- Assistance category
- Requested amount
- Request status
- Sponsor assignment
- Administrator comments

BUTTONS

Search
Finds assistance requests.

View Details
Displays detailed request information.

Update Status
Saves the selected request status and comments.

Assign Sponsor
Connects a sponsor to a selected request.

Refresh
Retrieves updated request records.

Back
Returns to the Admin Dashboard.

REQUEST STATUSES

Pending
The request is waiting for administrator review.

Approved
The request has been accepted.

Rejected
The request has been declined.

Completed
The request has been marked as finished.

WORKFLOW

Open Manage Requests
    -> Search request
    -> Select request
    -> View request details
    -> Review submitted information
    -> Assign sponsor when needed
    -> Select request status
    -> Enter administrator comment
    -> Save changes
    -> Refresh records

EXAMPLE

Original status : Pending
New status      : Approved

Admin comment   : Your request has been approved
                  for school material assistance.

The user can view the updated status and comment
through the User Dashboard.


--------------------------------------------------------
5.8 ManageSponsorsFrame.java
--------------------------------------------------------

Purpose:

ManageSponsorsFrame.java allows administrators
to manage sponsor information.

INPUT INFORMATION

- Sponsor name
- Phone number
- Support type
- Available amount

BUTTONS

Add
Registers a new sponsor.

Update
Modifies existing sponsor information.

Delete
Removes an eligible sponsor record.

Search
Finds sponsor information.

Refresh
Retrieves updated sponsor records.

Clear
Clears input fields.

Back
Returns to the Admin Dashboard.

IMPORTANT METHODS

Sponsor.list()

Retrieves and searches sponsor records.

Sponsor.save()

Inserts a new sponsor or updates an existing sponsor.

Sponsor.delete()

Deletes a sponsor record.

EXAMPLE

Sponsor name     : Demo Foundation
Support type     : Education
Available amount : 500,000 RWF

The administrator can assign registered sponsors
to assistance requests.



6. SUPPORTING JAVA CLASSES

--------------------------------------------------------
6.1 Main.java
--------------------------------------------------------

Purpose:

Main.java starts the application and contains
reusable methods used by different JFrame classes.

IMPORTANT METHODS

main()

The starting point of the Java application.

open()

Opens another JFrame and closes the previous window.

attempt()

Executes operations and handles errors.

confirm()

Displays a confirmation dialog.

required()

Checks whether required information is provided.

phone()

Validates phone number information.

money()

Validates and converts monetary values.

selected()

Retrieves the selected record from a JTable.

showRows()

Displays retrieved records inside a JTable.

Main.java reduces repeated code by providing
shared methods for different application windows.


--------------------------------------------------------
6.2 DatabaseConnection.java
--------------------------------------------------------

Purpose:

DatabaseConnection.java establishes communication
between Java and the MariaDB database.

DATABASE CONFIGURATION

Database Name : beyond_class_db
Server        : 127.0.0.1
Port          : 3306
Username      : root
Password      : Empty

IMPORTANT METHODS

connect()

Establishes and returns a database connection.

prepare()

Prepares SQL statements and supplies parameter values.

update()

Executes INSERT, UPDATE and DELETE operations.

query()

Executes SELECT queries and returns retrieved records
in a table model.

IMPORTANT JDBC COMMANDS

Connection
Represents a database connection.

DriverManager.getConnection()
Establishes database communication.

PreparedStatement
Executes parameterized SQL commands.

ResultSet
Holds retrieved database records.

executeQuery()
Executes SELECT queries.

executeUpdate()
Executes INSERT, UPDATE and DELETE commands.

SQLException
Represents database-related errors.


--------------------------------------------------------
6.3 User.java
--------------------------------------------------------

Purpose:

User.java manages user account information,
registration and authentication.

USER INFORMATION

- User ID
- Full name
- Phone number
- District
- Username
- Password hash
- User role

IMPORTANT METHODS

register()

Creates a new user account and saves registration
information into the database.

login()

Verifies username, password and selected account role.
Returns the authenticated user's information.

hash()

Generates a password hash using the password and salt.

User.java also provides information about the
authenticated user to other application classes.


--------------------------------------------------------
6.4 Request.java
--------------------------------------------------------

Purpose:

Request.java manages assistance request information
and database operations related to requests.

IMPORTANT METHODS

mine()

Retrieves requests belonging to the logged-in user.

details()

Retrieves detailed information about a selected
personal request.

save()

Creates a new request or updates an existing
pending request.

delete()

Deletes a pending request belonging to the user.

IMPORTANT INFORMATION

Request.java defines:

- Education assistance types
- Justice and protection assistance types
- Available request statuses

It also prevents normal users from modifying or
deleting requests that are no longer pending.


--------------------------------------------------------
6.5 Sponsor.java
--------------------------------------------------------

Purpose:

Sponsor.java manages sponsor information and
sponsor-related database operations.

IMPORTANT METHODS

list()

Retrieves and searches sponsors.

save()

Adds a new sponsor or updates an existing sponsor.

delete()

Removes a sponsor record.

toString()

Provides a readable sponsor name and identifier
for display in selection components.

Sponsor.java works together with
ManageSponsorsFrame.java and ManageRequestsFrame.java.



7. HOW JAVA CLASSES WORK TOGETHER


EXAMPLE 1: USER REGISTRATION

RegisterFrame.java
Receives registration information.

Main.java
Validates required fields and phone numbers.

User.java
Processes registration and hashes the password.

DatabaseConnection.java
Establishes database communication and executes SQL.

MariaDB
Stores the new user account.


EXAMPLE 2: USER LOGIN

WelcomeFrame.java
Receives the selected account type.

LoginFrame.java
Receives username and password.

User.java
Verifies authentication information.

DatabaseConnection.java
Executes the database query.

Users table
Provides stored account information.

AdminDashboard.java or UserDashboard.java
Displays the authorized functionalities.


EXAMPLE 3: SUBMITTING A REQUEST

UserDashboard.java
Opens the request form.

RequestFrame.java
Receives assistance request information.

Main.java
Validates entered information.

Request.java
Processes the request using save().

DatabaseConnection.java
Executes the INSERT command.

MariaDB
Stores the request with Pending status.

UserDashboard.java
Displays the submitted request.


EXAMPLE 4: MANAGING A REQUEST

AdminDashboard.java
Opens the request management window.

ManageRequestsFrame.java
Displays requests and receives administrator decisions.

Sponsor.java
Provides sponsor information.

DatabaseConnection.java
Executes database updates.

MariaDB
Stores the updated status, sponsor and comments.

UserDashboard.java
Displays the updated request information.



8. DATABASE STRUCTURE

Database Name: beyond_class_db

The database contains three main tables:

1. users
2. requests
3. sponsors


--------------------------------------------------------
8.1 USERS TABLE
--------------------------------------------------------

Purpose:
Stores user accounts and authentication information.

Main columns:

user_id         Unique user identifier
full_name       User's full name
phone           Phone number
district        User's district
username        Login username
password_hash   Hashed password
role            Admin or User


--------------------------------------------------------
8.2 REQUESTS TABLE
--------------------------------------------------------

Purpose:
Stores submitted assistance requests.

Main columns:

request_id      Unique request identifier
user_id         Identifies the applicant
category        Assistance category
assistance      Type of assistance
district        Applicant's district
amount          Requested amount
description     Request explanation
status          Current request status
sponsor_id      Assigned sponsor
admin_comment   Administrator feedback
request_date    Submission date


--------------------------------------------------------
8.3 SPONSORS TABLE
--------------------------------------------------------

Purpose:
Stores sponsor information.

Main information:

- Sponsor ID
- Sponsor name
- Phone number
- Support type
- Available amount




12. JAVA SWING COMPONENTS
========================================================

JFrame
Creates application windows.

JPanel
Groups graphical components.

JButton
Performs actions when clicked.

JLabel
Displays text and information.

JTextField
Receives user input.

JPasswordField
Receives masked passwords.

JTextArea
Receives longer descriptions and comments.

JTable
Displays database records.

JComboBox
Provides dropdown selections.

JScrollPane
Provides scrolling.

JOptionPane
Displays messages and confirmation dialogs.

DefaultTableModel
Manages table rows and columns.



9. PROJECT CONFIGURATION FILES


beyond_class_db.sql

Contains SQL commands for creating the database,
tables, relationships and default user accounts.


DatabaseConnection.java

Contains database connection settings and
reusable SQL execution methods.


mariadb.jar

Contains the JDBC driver required for communication
between Java and MariaDB.


.form files

Contain graphical design information generated
by NetBeans GUI Builder.

All eight JFrame classes have matching .form files.

They can be edited using the NetBeans Design tab
and drag-and-drop components.


