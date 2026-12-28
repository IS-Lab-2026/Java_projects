# CELTS — Campus Equipment Lending and Tracking System

A Java 17 Swing desktop project for Apache NetBeans and XAMPP MariaDB.
The blue dashboard is for administrators. Students use the mint dashboard.

## First run on Windows

1. Extract the complete ZIP. Install JDK 17 or newer and start MySQL and Apache in XAMPP.
2. Open http://localhost/phpmyadmin/ and select Import. Choose database/celts_db.sql and click Import. It creates celts_db, five tables, the inventory view and the initial administrator. If you already have an unrelated celts_db, back it up and choose a different database name in the two SQL scripts and database.properties before importing.
3. Optional demo data: import database/sample.sql after the first script for five equipment items.
4. Check database.properties in this folder. Defaults are 127.0.0.1 port 3306, root and a blank database password for local XAMPP. Adjust to your server. No manual library installation is required.
5. In NetBeans choose File > Open Project and select the CELTS folder containing build.xml. Run Project (F6). The entry point is celts.MainApp.
6. Alternatively double-click Start.bat with Java 17+ on PATH. That runs the included build. Use NetBeans Run Project to see source changes. From the project root you can also run java -jar app/CELTS.jar.

## Accounts

- Login as Admin with username **admin** and initial password **Admin123!** (case sensitive). Use Change Password after signing in. Reimporting SQL preserves an existing admin password.
- Choose Register as Student. Supply the unique registration number, full name, department, telephone and matching passwords of at least eight characters. Sign in with that same registration number and password. Leading zeros are preserved. There is no separate student username.
- Admin > Accounts lists students and allows registration and password resets. Students and admins can change their own passwords. The database login is separate from the application login.
- Use fictional data for coursework. Local self-registration does not verify enrollment against a university directory. The supplied database configuration is for local development.

## Demonstrate a loan

1. Register a student and sign in. Go to Find Equipment, select an available item and click Request selected item. Review My Requests. Students can cancel pending requests and see only their own loans and requests.
2. Log out. Sign in as admin. Use Requests to approve or reject a selected row. Approval reserves the item. Reject / Release also releases an approved reservation before issue.
3. Select the approved row again and click Issue approved item. Check the borrower, item, issue date and due date. Use YYYY-MM-DD. Click Issue Equipment when handing over the item. Other pending requests for the same item are rejected on issue.
4. Borrowers also lets staff add lecturers and staff for direct checkout. Admin > Issue supports direct loans of available equipment. A reserved item can only go to its approved borrower.
5. Overdue shows unreturned items after the due date. For a demonstration with a new item, issue it using a date three days ago and a due date yesterday. Overdue loans are counted within Borrowed.
6. Use Returns to choose an active loan and record its actual return date. Check Needs maintenance to keep it unavailable. After repairs, use Equipment, select the row, clear Under maintenance and click Update.
7. Reports filters lending history by issue date, including both endpoints. Inventory counts refer to today. Search filters the visible list. Refresh reloads database records.

## Editing and source guide

Open Source Packages > celts, double-click a window and select Design. Keep every .java and matching .form together. Forms use fixed coordinates and built-in colors. Move or resize components in Design. Resize the preferred frame size if adding controls. Keep existing variable names since Controller references them. Avoid manually editing guarded initComponents blocks. All 17 windows have separate GUI Builder forms.

- WelcomeFrame, RegisterFrame, AdminLoginFrame and StudentLoginFrame handle entry.
- AdminDashboard and StudentDashboard provide role-specific navigation.
- EquipmentFrame, BorrowersFrame, AccountsFrame and PasswordFrame handle records and credentials.
- FindFrame, MyRequestsFrame and RequestsFrame handle the request and review process.
- IssueFrame, ReturnFrame, OverdueFrame and ReportsFrame handle lending and reporting.
- MainApp starts Swing. Controller connects button handlers, navigation and table models.
- Session holds the authenticated identity. InputValidator checks text, phone numbers and dates.
- DBConnection handles JDBC and transaction boundaries. UserDAO handles registration and salted PBKDF2 password hashes. EquipmentDAO, BorrowerDAO and LoanDAO implement the corresponding data operations.

Tables: users, borrowers, equipment, requests and loans. The inventory view derives availability. Each item has a unique code. An item with historical loans or requests cannot be deleted. A unique active-item constraint prevents duplicate active loans.

If disconnected, check XAMPP, port, credentials and the imported schema, then click Refresh. Launch from the project folder so Java can find database.properties.

Includes MariaDB Connector/J 3.5.3 in lib/mariadb.jar under LGPL 2.1. Source: https://github.com/mariadb-corporation/mariadb-connector-j/tree/3.5.3
