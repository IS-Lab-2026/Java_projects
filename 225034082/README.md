# SCM - Supply Chain Management System

A desktop program (Java Swing) that helps a small business manage its **products, stock, suppliers,
purchases, customer orders and deliveries** in one place. The data is kept in a MySQL database that runs on XAMPP.

**Current version:** v1.4 (shown at the end of the window title, e.g. `SCM - Main Menu  [v1.4]`)

---

## 1. What the system does

| Area | What you can do |
|------|-----------------|
| Products | Add, update, delete, search products; each has a price, stock level and reorder level |
| Inventory | Stock In, Stock Out, stock levels, low-stock list, full history of stock movements |
| Suppliers | Keep supplier records and see which products each supplier provides |
| Purchase Orders | Buy from suppliers: **Pending -> Approved -> Received** (stock goes up when received) |
| Customer Orders | Sell to customers: stock goes down at once, an invoice is shown, **Pending -> Packed** |
| Shipments | Deliver a Packed order: **Dispatched -> In Transit -> Delivered** |
| Reports | Stock levels, low stock, orders, order summary, supplier performance, shipments, movements |
| Users | (Admin only) add users, reset passwords, rename users, enable/disable accounts |
| My Account | (every role) change your own password and your own username |
| Low-stock alert | The main menu warns you when a product is at or below its reorder level |

Orders are entered by staff (a Sales Officer) on behalf of customers. Customers do not log in.

## 2. Requirements

- Windows PC with **XAMPP** (MySQL; Apache only if you want phpMyAdmin)
- **NetBeans** with a JDK (version 17 or the one you have installed)
- Internet the first time, so Maven can download the MySQL driver

## 3. First-time setup

1. Open the **XAMPP Control Panel** and click **Start** next to **MySQL** and **Apache**.
2. Open <http://localhost/phpmyadmin> and click **Import**.
3. Choose one database file and click **Go**:
   - `database/scm_db.sql` - tables **plus sample data** (good for testing; shows 2 low-stock products)
   - `database/scm_db_clean.sql` - tables and the 5 logins only, **no data** (good for real use or the teacher's demo)
4. In NetBeans: **File -> Open Project** -> select this `SCM` folder (it is a Maven project).
5. Right-click the project -> **Clean and Build**, wait for BUILD SUCCESS, then right-click -> **Run**.
   If NetBeans complains about the Java version, open `pom.xml` and change `maven.compiler.release`
   (17) to the JDK version you use.

### Desktop icon (optional)
1. Do **Clean and Build** first (it creates `target/SCM-1.0-SNAPSHOT.jar`).
2. Double-click `Create-Desktop-Icon.bat`. An **SCM** icon appears on your Desktop.
3. Start MySQL in XAMPP, then double-click the SCM icon.

## 4. Logging in

There is no self-registration: only the Admin can create accounts (the system controls stock and money).

| Username | Password  | Role                |
|----------|-----------|---------------------|
| admin    | admin123  | Admin               |
| store    | store123  | Warehouse Manager   |
| buyer    | buyer123  | Procurement Officer |
| sales    | sales123  | Sales Officer       |
| driver   | driver123 | Logistics Officer   |

**Change these passwords before real use** (My Account, or Users -> Reset Password), because they are written in this file.

## 5. Roles: who can open what

| Role (short) | Screens they can open |
|--------------|-----------------------|
| Admin (ADM) | Everything |
| Warehouse Manager (WM) | Products, Inventory, Purchase Orders (receives goods), Reports, My Account |
| Procurement Officer (PRO) | Suppliers, Purchase Orders (creates them), Reports, My Account |
| Sales Officer (SLO) | Customer Orders, Reports, My Account |
| Logistics Officer (LO) | Customer Orders, Shipments, Reports, My Account |

Buttons for screens a role may not open are greyed out. Important actions are also checked inside the
screen, for example only the Admin can approve a purchase order or manage users.
("PO" means *Purchase Order* in this project, so the Procurement Officer is written PRO.)

## 6. The two main flows

**Buying (Purchase Order)**
`Procurement Officer creates PO (Pending)` -> `Admin approves (Approved)` -> `Warehouse Manager receives (Received, stock +)`

**Selling and delivering (Customer Order)**
`Sales Officer creates order (stock -, invoice, Pending)` -> `Packed` -> `Logistics Officer creates shipment (order Shipped)` -> `Delivered`

## 7. Users and accounts

- **Add a person:** log in as admin -> Users -> fill username, full name, password, choose the role -> Add User.
- **Reset password / Rename user / Enable-Disable:** Users screen, Admin only. A disabled person cannot log in,
  and their history is kept. You cannot disable your own account.
- **Renaming** also updates the "who did it" columns in old stock and order records, so history stays consistent.
- **Everyone** can use **My Account** on the main menu to change their own password (needs the current one) and
  their own username.
- To use the program from other computers, their copy must connect to the XAMPP PC's address instead of `localhost`
  (see `DB.java`). For a class demo, one computer is enough.

## 8. Colours

- Login screen: **blue**.
- All screens after logging in: **green and beige** (green buttons and header bands, beige background,
  beige table rows). Red is kept for Delete, Exit and Logout.
- To change a colour, edit the palette at the top of `Ui.java` (`APP_GREEN`, `APP_DARK_GREEN`, `APP_BEIGE`, and the
  `TABLE_...` codes for the tables). Every screen follows.

## 9. Project files (package `com.mycompany.scm`)

| File | Job |
|------|-----|
| `SCM.java` | Starts the program and opens the Login screen |
| `Session.java` | Remembers who is logged in and which role may open which screen |
| `DB.java` | **All** database code (connect, run, getRow, getValue, showTable, renameUser) |
| `Ui.java` | Helpers that build labels, boxes, buttons, and the colours and fonts |
| `LoginFrame`, `MainMenuFrame` | Login screen and main menu |
| `ProductsFrame`, `InventoryFrame`, `SuppliersFrame` | Stock side |
| `PurchaseOrdersFrame` | Buying from suppliers |
| `CustomerOrdersFrame` | Selling, invoices |
| `ShipmentsFrame` | Delivery |
| `ReportsFrame`, `LowStockFrame` | Reports and the low-stock list |
| `UsersFrame`, `AccountFrame` | Admin user management, and "My Account" for everyone |

Database tables: `users`, `suppliers`, `products`, `stock_movements`, `purchase_orders`, `customer_orders`, `shipments`.
Passwords are never stored as plain text; the database scrambles them with SHA-256.

Code outside the class notes: `JPasswordField` (hides the password), `Double.parseDouble` (prices), JDBC
(`Connection`, `PreparedStatement`, `ResultSet`), and the helper classes `DB` and `Ui`.

## 10. Emptying the data (for a clean demo)

Import `database/scm_db_clean.sql` in phpMyAdmin (scm_db -> Import). It deletes **everything** and keeps only the 5 logins.
This cannot be undone. To keep only the admin, then open the **SQL** tab (with `scm_db` selected) and run:

```sql
DELETE FROM users WHERE username <> 'admin';
```

## 11. After you receive a new version

1. Extract the new zip into a **fresh folder** and open that folder in NetBeans (not an old copy).
2. Right-click SCM -> **Clean and Build** -> **Run**.
3. Check the title bar. It must end with the version, e.g. `SCM - Main Menu  [v1.4]`.
4. If you use the desktop icon, run `Create-Desktop-Icon.bat` again, otherwise the icon starts the OLD version.

## 12. Troubleshooting

| Problem | What to do |
|---------|-----------|
| "Cannot reach the database" at login | Start **MySQL** in XAMPP (green, port 3306) and make sure `scm_db` was imported |
| phpMyAdmin says "target machine actively refused it" or "server has gone away" | MySQL is not running. Start it, then open phpMyAdmin in a **new tab** (not Back or Refresh) |
| MySQL keeps stopping | Always click **Stop** next to MySQL (and Apache) before closing XAMPP or shutting the PC down. Add `D:\xampp` to the antivirus exclusions. Never delete files in `xampp\mysql\data` |
| Old colours or no version number | You are running an old copy: see section 11 |
| Wrong username or password | Check caps lock; passwords are case-sensitive. The Admin can reset any password |

## 13. Version history

- **v1.4** - green and beige colours after login; README rewritten
- **v1.3** - My Account for every role, Rename User, version number in title bars, smaller table font
- **Earlier versions** - first release: all modules, roles, reports, low-stock alert, desktop icon
