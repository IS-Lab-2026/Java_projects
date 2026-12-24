               REG NO : 225033181
               Names: DUSINGIZIMANA Edinamique
              PHARMACY MANAGEMENT SYSTEM
                 PROJECT SUMMARY

========================================================
1. PROJECT OVERVIEW
========================================================

The Pharmacy Management System is a Java desktop
application used to manage medicines, available stock,
customers and sales transactions.

The system contains two types of users:
- Administrator
- Pharmacy Worker

Project Name   : PharmacySystem
Package Name   : pharmacy
Main Class     : Welcome.java
Database Name  : pharmacy_db
Database Port  : 3306
IDE            : NetBeans
Language       : Java
Java Version   : JDK 17

The project contains 16 Java files:

- 9 JFrame classes
- 7 supporting Java classes


========================================================
2. TECHNOLOGIES USED
========================================================

Java        : Implements application logic.
Java Swing  : Creates graphical user interfaces.
JFrame      : Creates application windows.
NetBeans    : Develops and runs Java applications.
MariaDB     : Stores application information.
XAMPP       : Runs the local database server.
phpMyAdmin  : Manages database tables.
JDBC        : Connects Java to the database.
Maven       : Manages dependencies and project builds.
SQL         : Manages database records.


========================================================
3. USER ACCOUNTS AND RESPONSIBILITIES
========================================================

ADMINISTRATOR

Username : admin
Password : admin123

Responsibilities:

- Add medicine
- Update medicine
- View available stock
- Record sales
- View total sales
- Delete medicine
- Logout


PHARMACY WORKER

Username : worker1
Password : worker123

Responsibilities:

- Search medicines
- Check available medicine quantities
- Record sales
- View sales history
- Logout

These are the default accounts for a new installation.


========================================================
4. GENERAL SYSTEM WORKFLOW
========================================================

1. The application starts from Welcome.java.

2. The user selects Admin Login or Worker Login.

3. Login.java receives the username and password.

4. PharmacyDAO.java verifies the credentials using
   a connection established by Database.java.

5. If credentials are incorrect, an error appears.

6. If credentials are correct, Session.java stores
   the username and role.

7. MainMenu.java displays authorized functionalities.

8. The user performs the required operations.

9. Information is saved or retrieved from MariaDB.

10. The graphical interface displays updated records.

11. Logout clears the session and returns the user
    to the Welcome page.


========================================================
5. EXPLANATION OF ALL JFRAME CLASSES
========================================================

--------------------------------------------------------
5.1 Welcome.java
--------------------------------------------------------

Purpose:
The starting window of the application.

Buttons:

Admin Login  : Opens administrator login.
Worker Login : Opens pharmacy worker login.
Exit         : Terminates the application.

Important methods:

main()
Starts the application.

Welcome()
Initializes the Welcome window.

openLogin()
Opens Login.java according to the selected role.

Important code:

new Welcome().setVisible(true);

Creates and displays the Welcome JFrame.

openLogin(Session.Role.ADMIN);

Opens administrator login.

System.exit(0);

Closes the entire application.


--------------------------------------------------------
5.2 Login.java
--------------------------------------------------------

Purpose:
Authenticates users before accessing the system.

Components:

- Username field
- Password field
- Show Password checkbox
- Login button
- Back button

Important methods:

attemptLogin()
Validates credentials and performs authentication.

setBusy()
Controls components during authentication.

Important code:

dao.authenticate(username, password, role);

Verifies credentials against the users table.

Session.start(name, role);

Stores the authenticated username and role.

new MainMenu().setVisible(true);

Opens the main menu after successful login.


--------------------------------------------------------
5.3 MainMenu.java
--------------------------------------------------------

Purpose:
Displays available operations according to the
logged-in user's role.

Administrator buttons:

- Add Medicine in Stock
- Update Medicine
- View Medicines in Stock
- View Total Sales
- Record Sales
- Delete Medicine
- Logout

Worker buttons:

- Record Sales
- Logout

Important methods:

addOption()
Creates navigation buttons and opens corresponding
JFrame classes.

Session.isAdmin()
Checks whether the user is an administrator.

Session.logoutFrom()
Confirms logout and ends the session.

Important code:

if (Session.isAdmin())

Determines which operations should be displayed.

dispose();

Closes the current window.


--------------------------------------------------------
5.4 AddMedicine.java
--------------------------------------------------------

Purpose:
Registers new medicines and increases existing stock.

Input fields:

- Medicine name
- Unit price
- Quantity

Buttons:

Add to stock : Saves medicine information.
Search       : Finds medicines by name.
Refresh      : Retrieves updated records.
Back         : Returns to the main menu.
Logout       : Ends the session.

Important methods:

addMedicine()
Validates and saves medicine information.

filterInventory()
Searches available medicines.

reload()
Retrieves database records.

display()
Displays retrieved information in the JTable.

runTask()
Performs database operations in the background.

Important code:

dao.addStock(name, price, units);

Saves medicine information into the database.

Example:

Existing stock : 100
Added stock    : 50

New stock = 100 + 50 = 150 units


--------------------------------------------------------
5.5 UpdateMedicine.java
--------------------------------------------------------

Purpose:
Modifies existing medicine information.

Buttons:

Search  : Finds medicine by name or ID.
Update  : Saves modified information.
Clear   : Resets selection and search.
Refresh : Reloads medicine records.
Back    : Returns to the main menu.
Logout  : Ends the session.

Important methods:

selectMedicine()
Retrieves a selected medicine from the JTable.

search()
Finds the required medicine.

saveChanges()
Validates and submits modified information.

clearFields()
Clears search and selection.

load()
Updates and retrieves medicine records.

Important code:

medicineTable.getSelectedRow();

Retrieves the selected table row.

txtMedicineId.setEditable(false);

Prevents modification of the medicine ID.

dao.updateMedicine(original, replacement);

Updates medicine information in the database.

Difference between Add and Update:

Existing quantity = 100

Add 20 units    = 120 units
Update to 20    = 20 units


--------------------------------------------------------
5.6 ViewStock.java
--------------------------------------------------------

Purpose:
Displays medicines and calculates inventory statistics.

Information displayed:

- Medicine ID
- Medicine name
- Unit price
- Available quantity
- Stock value
- Total medicines
- Total units
- Out-of-stock medicines

Buttons:

Search, Refresh, Back and Logout.

Important methods:

load()
Retrieves medicines from the database.

filter()
Searches medicines and calculates stock statistics.

Important code:

long worth = (long) m.price() * m.stock();

Calculates stock value.

units += m.stock();

Calculates total available units.

if (m.stock() == 0)
    outOfStock++;

Counts medicines with zero stock.

Formula:

Stock Value = Unit Price x Available Quantity

Example:

500 x 100 = 50,000 RWF


--------------------------------------------------------
5.7 RecordSales.java
--------------------------------------------------------

Purpose:
Records medicine sales and automatically deducts
sold quantities from stock.

Input fields:

- Medicine
- Quantity
- Customer name
- Phone number
- Pharmacy worker
- Date and time
- Total amount

Buttons:

Record sale : Saves the transaction.
Search      : Finds available medicines.
Refresh     : Updates stock and sales history.
Back        : Returns to the main menu.
Logout      : Ends the session.

Important methods:

recordSale()
Validates and processes the sale.

updateTotal()
Automatically calculates the selling amount.

filterInventory()
Searches available medicines.

updateClock()
Updates the displayed date and time.

display()
Displays stock and sales history.

reload()
Retrieves current database records.

Important code:

workerInput.setText(Session.username());

Automatically identifies the logged-in worker.

workerInput.setEditable(false);

Prevents changing the worker's name.

medicineInput.getSelectedItem();

Retrieves the selected medicine.

unitsInput.getValue();

Retrieves the quantity being sold.

long amount = medicine.total(units);

Calculates total selling amount.

dao.sell(medicine, units, customer, phone, worker);

Processes and saves the sales transaction.

SALES WORKFLOW

1. Select medicine.
2. Enter quantity.
3. Calculate total amount.
4. Enter customer information.
5. Identify the logged-in worker.
6. Validate stock availability.
7. Deduct sold quantity.
8. Retrieve or create customer and worker IDs.
9. Insert the sales record.
10. Commit the transaction.
11. Refresh stock and sales history.

If a database operation fails, rollback cancels
uncommitted transaction changes.

Example:

Medicine        : Paracetamol
Unit price      : 500 RWF
Available stock : 100
Quantity sold   : 5

Total Amount = 500 x 5 = 2,500 RWF

Remaining Stock = 100 - 5 = 95 units


--------------------------------------------------------
5.8 TotalSales.java
--------------------------------------------------------

Purpose:
Displays sales transactions and calculates revenue.

Information displayed:

- Total sales amount
- Number of transactions
- Total units sold
- Customer information
- Medicine name
- Worker name
- Date and time

Buttons:

Search, Refresh, Back and Logout.

Important methods:

load()
Retrieves sales records.

filter()
Filters sales records and calculates totals.

card()
Creates panels for displaying sales statistics.

Important code:

amount += s.total();

Calculates total revenue.

units += s.quantity();

Calculates total units sold.

count++;

Counts sales transactions.

Example:

Sale 1 = 2,500 RWF
Sale 2 = 3,000 RWF
Sale 3 = 1,600 RWF

Total Sales = 7,100 RWF

Total Transactions = 3

Total sales represent revenue. Profit calculation
also requires purchasing costs.


--------------------------------------------------------
5.9 DeleteMedicine.java
--------------------------------------------------------

Purpose:
Removes eligible medicine records from the database.

Buttons:

- Search
- Delete selected medicine
- Refresh
- Back
- Logout

Important methods:

filter()
Searches medicine records.

deleteSelected()
Checks the selected medicine and requests confirmation.

run()
Performs deletion and reloads medicine records.

Important code:

table.getSelectedRow();

Retrieves the selected medicine row.

JOptionPane.showConfirmDialog();

Requests confirmation before deletion.

dao.deleteMedicine(medicine);

Deletes the selected medicine from the database.

Medicines linked to existing sales are protected
from deletion by foreign key constraints.


========================================================
6. SUPPORTING JAVA CLASSES
========================================================

--------------------------------------------------------
6.1 Database.java
--------------------------------------------------------

Purpose:
Establishes communication between Java and MariaDB.

Important methods and commands:

Database.open()
Creates and returns a database connection.

Properties
Stores database configuration settings.

settings.load()
Reads database.properties.

DriverManager.getConnection()
Establishes the database connection.

Connection db = Database.open();

Allows other classes to access the database.


--------------------------------------------------------
6.2 PharmacyDAO.java
--------------------------------------------------------

DAO means Data Access Object.

Purpose:
Executes SQL commands and manages database operations.

Important methods:

authenticate()
Verifies username, password hash and role.

listMedicines()
Retrieves medicine records.

readMedicines()
Converts database results into Medicine objects.

addStock()
Inserts medicine or increases existing stock.

updateMedicine()
Modifies medicine information.

deleteMedicine()
Deletes eligible medicine records.

load()
Retrieves medicines and sales history.

person()
Creates or retrieves customer and worker IDs.

sell()
Deducts stock and saves a sales transaction.

Snapshot
Groups medicine and sales lists together.


--------------------------------------------------------
6.3 Medicine.java
--------------------------------------------------------

Purpose:
Represents medicine information and performs
medicine-related calculations.

Attributes:

id      : Medicine identifier
name    : Medicine name
price   : Unit price
stock   : Available quantity

Important methods:

total(int quantity)
Validates quantity and calculates selling amount.

toString()
Returns the medicine name for display.

Example:

Medicine m = new Medicine(
    1, "Paracetamol", 500, 100
);

m.id();       Returns medicine ID.
m.name();     Returns medicine name.
m.price();    Returns selling price.
m.stock();    Returns available quantity.
m.total(5);   Returns 2,500 RWF.


--------------------------------------------------------
6.4 Sale.java
--------------------------------------------------------

Purpose:
Represents an individual sales transaction.

Attributes:

time      : Transaction date and time
customer  : Customer name
phone     : Customer contact
medicine  : Sold medicine
quantity  : Quantity sold
total     : Total selling amount
worker    : Person who recorded the sale

Important methods:

sale.time();
sale.customer();
sale.phone();
sale.medicine();
sale.quantity();
sale.total();
sale.worker();

These methods retrieve sales information displayed
in RecordSales.java and TotalSales.java.

Medicine.java and Sale.java are Java records used
to hold and retrieve related information.


--------------------------------------------------------
6.5 Session.java
--------------------------------------------------------

Purpose:
Manages logged-in users and access permissions.

Important methods:

start()
Starts a user session.

end()
Clears the current session.

isLoggedIn()
Checks whether a user is authenticated.

isAdmin()
Checks whether the user is an administrator.

username()
Returns the logged-in username.

roleLabel()
Returns the user's role.

guard()
Checks permission to access a JFrame.

logoutFrom()
Confirms and performs logout.

addLogout()
Adds session information and the Logout button.

Important code:

Session.guard(this, true);

Requires administrator access.

Session.guard(this, false);

Allows any authenticated user.


--------------------------------------------------------
6.6 FormSupport.java
--------------------------------------------------------

Purpose:
Provides reusable validation and formatting methods.

Important methods:

required()
Prevents empty or excessively long input.

positive()
Requires a positive whole number.

money()
Formats monetary amounts.

configureTable()
Configures JTable columns and appearance and
prevents direct editing of table cells.

Example:

int price = positive(priceField, "unit price");

500  : Accepted
0    : Rejected
-100 : Rejected
ABC  : Rejected


--------------------------------------------------------
6.7 Theme.java
--------------------------------------------------------

Purpose:
Maintains a consistent graphical appearance.

Important methods:

primary()
Creates primary action buttons.

danger()
Creates buttons using the danger style.

soft()
Creates softer-coloured buttons.

title()
Creates styled headings.

content()
Creates the main content area.

header()
Creates a consistent window header.

Example:

JButton loginButton = Theme.primary("Login");


========================================================
7. HOW ALL JAVA CLASSES WORK TOGETHER
========================================================

EXAMPLE: RECORDING A SALE

RecordSales.java
Receives sales information.

Session.java
Identifies the logged-in worker.

Medicine.java
Validates stock and calculates total amount.

FormSupport.java
Validates customer information.

PharmacyDAO.java
Prepares and executes database operations.

Database.java
Establishes the database connection.

MariaDB
Stores the sale and updates stock.

Sale.java
Represents recorded sales information.

RecordSales.java
Displays updated stock and sales history.

Theme.java
Controls the graphical appearance of the interface.


========================================================
8. DATABASE STRUCTURE
========================================================

Database Name: pharmacy_db

The database contains five tables.


1. USERS TABLE

Stores authentication accounts.

- user_id         Primary key
- username        Account username
- password_hash   Hashed password
- role            ADMIN or WORKER


2. MEDICINES TABLE

Stores medicine information.

- medicine_id     Primary key
- name            Medicine name
- unit_price      Selling price
- quantity        Available stock


3. CUSTOMERS TABLE

Stores customer information.

- customer_id     Primary key
- name            Customer name
- phone           Customer contact


4. WORKERS TABLE

Identifies people who record sales.

- worker_id       Primary key
- name            Worker name


5. SALES TABLE

Stores sales transactions.

- sale_id         Primary key
- medicine_id     Foreign key
- customer_id     Foreign key
- worker_id       Foreign key
- quantity        Quantity sold
- unit_price      Selling price
- total_price     Total amount
- sale_datetime   Date and time

========================================================
9. JAVA SWING COMPONENTS
========================================================

JFrame          : Creates windows.
JPanel          : Groups components.
JButton         : Performs actions.
JLabel          : Displays information.
JTextField      : Receives text.
JPasswordField  : Receives masked passwords.
JCheckBox       : Selects an option.
JTable          : Displays records.
JComboBox       : Provides dropdown selections.
JSpinner        : Receives numerical selections.
JScrollPane     : Provides scrolling.
JOptionPane     : Displays messages and confirmations.
JMenuBar        : Displays session controls.
DefaultTableModel: Manages table records.
Timer           : Repeats operations at intervals.
SwingWorker     : Performs background operations.

========================================================
10. CONFIGURATION FILES
========================================================

database.properties

Contains the database URL, username, password
and connection timeout settings.

pharmacy_db.sql

Contains SQL commands for creating the database,
tables, relationships and default accounts.

pom.xml

Contains Maven configuration, Java version,
main class and database driver dependencies.

.form files

Contain graphical design information for NetBeans
GUI Builder.

Three frames have matching .form files:

- AddMedicine.java
- UpdateMedicine.java
- RecordSales.java

The other six frames are designed through Java code.


========================================================
