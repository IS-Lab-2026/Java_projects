# Small Shop Credit and Debt Management System
Student: ISINGIZWE Emmanuel (225093218)

A Java Swing desktop application that records goods sold on credit and customer payments.

## Requirements
- JDK 17 or newer and Apache NetBeans
- Internet for the first build (downloads the MySQL driver)
- XAMPP (start MySQL before running the app)

## How to run
1. In NetBeans: File > Open Project > ShopCredit.
2. Right-click the project > Build.
3. Right-click the project > Run.
4. Log in with username `admin` and password `admin123` (demo account written in the code).

## How to use
1. Customers tab: search. If not found, enter name, phone (10 digits) and address, then Register.
2. Click a customer's row to select them.
3. Credit and payments tab: enter description, amount (RWF) and date, then Record credit or Record payment.
4. Debt overview tab: customers who still owe, and the total.
5. Click Exit when finished.

## Rules
Balance = total credit - total payments.
The system rejects empty fields, zero or negative amounts, duplicate phone numbers,
future dates and payments larger than the balance.

## Structure (Model-View-Controller)
| File | Purpose |
|---|---|
| Main.java | Starts the application |
| model/Dao.java | Database tables, queries and balance calculation |
| view/LoginView.java | Login window |
| view/MainView.java | Main window with three tabs |
| controller/ShopController.java | Button actions and input checks |

## Data
Saved in the MySQL database `shop_credit_db`. The app creates it and its tables if missing.

## Limitations
One shop and one owner account. No mobile money or bank payments, suppliers or full accounting.

## SQL script
`database/shop_credit.sql` creates the MySQL version of the tables with sample data.
In phpMyAdmin, open the Import tab, choose the file and click Go.
The application uses this same database. Importing is only needed for the sample data.
