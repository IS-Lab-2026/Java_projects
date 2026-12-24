Names: DUSINGIZIMANA Edinamique
REG NO: 225033181


# Pharmacy Management System

This Java desktop application tracks medicine stock and records sales in Rwandan francs (RWF). An administrator manages inventory and reviews sales. A worker signs in to record sales. Each successful sale reduces stock and saves the selling price, customer, time and signed-in username.

This guide covers `Pharmacy_MS(1).zip`. The NetBeans project is **PharmacySystem**, the project folder is `Pharmacy_MS/PharmacyFrames`, the Java package is `pharmacy` and the database is **pharmacy_db**. Place this README alongside `pom.xml`.

## 1. Run the project



### Starter accounts

| Welcome button | Username | Initial password | Menu access |
|---|---|---|---|
| Admin Login | `admin` | `admin123` | All six operations |
| Worker Login | `worker1` | `worker123` | Record Sales |



## 2. Try a complete sale

Use fictional data in a fresh test database.

1. Log in as **Admin**. Open **Add Medicine in Stock**, enter `Sample A`, a price of `500` RWF and a quantity of `20`. Click **+ Add to stock**.
2. Open **View Medicines in Stock**. The stock value should be 20 × 500 = **10,000 RWF**.
3. Log out and use **Worker Login**. Open **Record Sales**, select `Sample A`, enter 3 units, customer `Demo Customer` and a sample phone number such as `0000000000`. The worker field should show `worker1`.
4. Confirm that the displayed total is **1,500 RWF**, then click **Record sale** once. Check that 17 units remain and the sale appears in the history table.
5. Log back in as Admin. In **View Total Sales**, search for `Sample A`. With only this example sale, the report should show 1 sale, 3 units and 1,500 RWF. The remaining stock value is 8,500 RWF.

## 3. Screens, buttons and methods

The project has nine Swing windows. **Back** returns to the main menu from an operation screen or to Welcome from Login. **Logout** asks for confirmation, clears the session and returns to Welcome. **Search** filters data already loaded into memory. **Refresh** reads current records from MariaDB.

| JFrame | Who can open it | Controls and behavior |
|---|---|---|
| `Welcome.java` | Everyone | **Admin Login** and **Worker Login** call `openLogin(role)` with the chosen role. **Exit** closes the application. |
| `Login.java` | Everyone | **Show password** toggles masking. **Login** calls `attemptLogin()`. Enter in the username field moves to the password field. Enter in the password field submits. **Back** returns to Welcome. |
| `MainMenu.java` | Both roles | `addOption()` creates each permitted button and opens its JFrame. Admin sees all six operations below. Worker sees Record Sales. Both can log out. |
| `AddMedicine.java` | Admin | **Search** filters by medicine name. **+ Add to stock** calls `addMedicine()`. A new name creates a medicine. An existing name increases its quantity and prompts for confirmation if the selling price changes. |
| `UpdateMedicine.java` | Admin | **Search** finds a name or exact ID. Selecting a row calls `selectMedicine()` and fills the fields. **Clear** resets search and selection. **Update** calls `saveChanges()`, asks for confirmation and replaces the stock balance. The ID stays fixed. |
| `ViewStock.java` | Admin | **Search** by name or exact ID. `filter()` recalculates the number of medicines, total units, selling value and number of out-of-stock medicines for the visible rows. |
| `TotalSales.java` | Admin | **Search** by customer, phone, medicine or worker. `filter()` recalculates the sales amount, number of sales and units sold for matching rows. Clear the search and search again to show all sales. |
| `RecordSales.java` | Both roles | **Search** filters the stock list. Choosing a medicine or changing quantity calls `updateTotal()`. **Record sale** calls `recordSale()`, validates the inputs, saves the transaction and refreshes stock and sales history. |
| `DeleteMedicine.java` | Admin | **Search** by name or exact ID. Select a row and click **Delete selected medicine**. `deleteSelected()` shows the quantity and asks for confirmation before requesting permanent deletion. |

**Adding and updating stock have different effects.** With 20 units in stock, adding 5 produces 25. Entering 5 in Update Medicine sets the balance to 5. An update can set stock to zero. A delivery must be positive.

**Deletion is permanent.** The code allows deletion of an unsold medicine even if its quantity is positive. The supplied foreign key prevents deleting a medicine referenced by a sale. Use Update Medicine to correct the quantity of an existing item.

## 4. How the Java files work together

A JFrame is a Java class that represents a window. It collects input and displays results. The seven supporting files below provide the shared logic used by those windows.

| Source file | Purpose and important methods |
|---|---|
| `Database.java` | `open()` reads `database.properties` from the working directory and calls `DriverManager.getConnection()` to create a JDBC connection. |
| `PharmacyDAO.java` | The Data Access Object runs SQL. `authenticate()` checks login details. `listMedicines()` and `readMedicines()` retrieve stock. `load()` returns a `Snapshot` containing medicines and sales. `addStock()`, `updateMedicine()`, `deleteMedicine()` and `sell()` change records. `person()` creates or retrieves a customer or worker ID. |
| `Medicine.java` | A Java record holding ID, name, unit price and stock. `total(quantity)` rejects unavailable quantities and calculates the selling amount. `toString()` displays the name in Swing controls. |
| `Sale.java` | A Java record holding time, customer, phone, medicine, quantity, total and worker. It supplies one row of sales history. |
| `Session.java` | `start()` stores the username and role. `isAdmin()` controls menu options. `guard()` checks screen access. `addLogout()` adds the user bar. `logoutFrom()` and `end()` handle sign-out. |
| `FormSupport.java` | `required()` checks text and length. `positive()` checks positive whole numbers. `money()` formats amounts. `configureTable()` sets up read-only tables. |
| `Theme.java` | Provides shared colors, headings, panels and button styles. Methods such as `primary()`, `danger()`, `title()` and `header()` keep screens consistent. |


## 5. Database structure

| Table | Main columns | Relationship or rule |
|---|---|---|
| `users` | `user_id`, `username`, `password_hash`, `role` | Unique login name and either ADMIN or WORKER. |
| `medicines` | `medicine_id`, `name`, `unit_price`, `quantity` | Unique name, positive price and nonnegative stock. |
| `customers` | `customer_id`, `name`, `phone` | A matching name and phone identify an existing customer. |
| `workers` | `worker_id`, `name` | Unique name used for sales attribution. The application uses the signed-in username. |
| `sales` | `sale_id`, `medicine_id`, `customer_id`, `worker_id`, `quantity`, `unit_price`, `total_price`, `sale_datetime` | Each row references one medicine, one customer and one worker. Each can appear in many sales. |

The `users` table handles login. The `workers` table identifies who recorded a sale. There is no direct foreign key between them. A sale stores its own price, so later price changes preserve earlier totals. The report joins the current medicine name, so renaming a medicine can change the name displayed in older sales.

