# SimplePOS – Point of Sale Management System

## 1. Project Overview

**SimplePOS** is a Java-based desktop Point of Sale (POS) application designed to support basic retail shop operations. It provides separate interfaces for administrators and cashiers, with a MySQL/MariaDB database used to store user accounts, product information, sales transactions, and the items included in each sale.

The application is built with Java Swing for its graphical user interface and JDBC for communication with the database.

## 2. Main Features

### 2.1 User Authentication and Roles
- Users log in using a username and password.
- The application checks the account role after successful authentication.
- Administrators are directed to the administration dashboard.
- Other user accounts are directed to the cashier interface.

### 2.2 Product and Stock Management
Administrators can:
- Add products using a product code, name, price, and quantity.
- Update a selected product's price and stock quantity.
- Delete selected products, subject to database relationships.
- Search products by name or product code.
- View product information and available stock.

### 2.3 Sales and Checkout
Cashiers can:
- Search for products by name or product code.
- Select available products and enter quantities.
- Add products to a shopping cart.
- Update the quantity of a selected cart item or remove an item.
- View item subtotals and the total sale amount.
- Enter the amount received from the customer.
- Complete checkout only when the amount paid is at least equal to the sale total.
- View the calculated change.

After a successful checkout, the application records the sale and its individual items in the database and reduces the corresponding product stock.

### 2.4 Receipt
After checkout, a receipt is displayed in the cashier interface. It includes the sale number, date, cashier, purchased items, total amount, amount paid, and change. Amounts are displayed in Rwandan francs (Rwf).

### 2.5 Low-Stock Warning
The application uses a low-stock threshold of **5 units**. After checkout, it warns the cashier when a purchased product's remaining stock is at or below this threshold.

### 2.6 Sales Reports
The administrator dashboard provides:
- A list of recorded sales.
- The total sales amount for the current day.
- A list of up to five top-selling products, based on quantities sold.

### 2.7 User Management
Administrators can:
- View registered users.
- Add user accounts and assign the `ADMIN` or `CASHIER` role.
- Update a selected user's password and role.
- Delete selected user accounts.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application programming language |
| Java Swing | Desktop graphical user interface |
| JDBC | Database connectivity |
| MySQL / MariaDB | Relational database |
| MySQL Connector/J | JDBC database driver |
| Apache NetBeans | Project development environment |
| Apache Ant | Project build process |

The project configuration specifies Java source and target level **26**. Use a compatible JDK when building the project.

## 4. Project Structure

The main application is located in `SimplePOS/SimplePOS/`.

```text
225075966/
│
├── pos_db.sql
│
└── SimplePOS/
    └── SimplePOS/
        ├── src/
        │   ├── controller/
        │   │   ├── Main.java
        │   │   └── POSController.java
        │   │
        │   ├── db/
        │   │   └── DBConnection.java
        │   │
        │   ├── model/
        │   │   ├── Product.java
        │   │   ├── SaleItem.java
        │   │   └── User.java
        │   │
        │   └── view/
        │       ├── AdminDashboardView.java
        │       ├── CashierView.java
        │       └── LoginView.java
        │
        ├── nbproject/
        ├── build/
        ├── dist/
        │   ├── SimplePOS.jar
        │   └── lib/
        │       └── mysql-connector-j-26.10.0.jar
        │
        ├── build.xml
        ├── manifest.mf
        └── SimplePOS.iml
```

### Application architecture

The source code follows an MVC-style separation:

- **Model:** Holds application data and related objects. The `Product`, `SaleItem`, and `User` classes are in this layer.
- **View:** Provides the graphical interfaces for login, administration, and cashier operations.
- **Controller:** The `POSController` handles user actions, authentication, product operations, cart processing, checkout, and reporting.
- **Database connection:** `DBConnection` provides the JDBC connection used to communicate with the database.

The application starts through `controller.Main`.

## 5. Database Design

The supplied database script is `pos_db.sql`. It creates the database structure for `pos_db` and includes sample records.

The database has four tables:

| Table | Description |
|---|---|
| `users` | Stores usernames, passwords, and account roles. |
| `products` | Stores product codes, names, prices, and available quantities. |
| `sales` | Stores completed sales, cashier names, totals, amounts paid, change, and sale dates. |
| `sale_items` | Stores the products and quantities associated with each sale, including their prices and subtotals. |

### Relationships

- One sale can contain multiple sale items.
- Each sale item references a sale through `sale_id`.
- Each sale item references a product through `product_id`.
- Product codes and usernames are unique.

The database uses InnoDB tables and foreign-key constraints for the sale-item relationships.

## 6. Installation and Setup

### Requirements

Before running the application, install:

1. Java Development Kit (JDK) compatible with the project's Java 26 configuration.
2. Apache NetBeans IDE with Java project support.
3. MySQL Server or a compatible MariaDB server.
4. MySQL Connector/J JDBC driver.
5. phpMyAdmin or another MySQL database management tool (optional, but useful for importing the database).

### Step 1: Extract the project

Extract the submitted ZIP archive.

Open the application project directory:

```text
225075966/SimplePOS/SimplePOS/
```

### Step 2: Create and import the database

Start the MySQL/MariaDB database service.

Import the supplied SQL file:

```text
225075966/pos_db.sql
```

For example, using the MySQL command-line client:

```bash
mysql -u root -p < pos_db.sql
```

If the local database root account has no password, press Enter when prompted. Alternatively, import `pos_db.sql` using phpMyAdmin.

The SQL script creates and populates the `pos_db` database.

### Step 3: Configure the database connection

Open:

```text
src/db/DBConnection.java
```

The supplied configuration is:

```java
private static final String URL = "jdbc:mysql://localhost:3306/pos_db";
private static final String USER = "root";
private static final String PASSWORD = "";
```

These are the default settings in the submitted source code. Update the username and password to match the local MySQL/MariaDB configuration.

For example:

```java
private static final String URL = "jdbc:mysql://localhost:3306/pos_db";
private static final String USER = "root";
private static final String PASSWORD = "your_database_password";
```

Make sure the database server is running and the `pos_db` database exists before starting the application.

### Step 4: Configure the JDBC driver

The project uses MySQL Connector/J.

The submitted distribution contains the driver at:

```text
dist/lib/mysql-connector-j-26.10.0.jar
```

If NetBeans cannot resolve the driver when opening the project on another computer, add the Connector/J JAR to the project's Libraries or update the driver reference in Project Properties to point to the JAR's actual location.

### Step 5: Open and run the application

1. Open Apache NetBeans.
2. Select **File → Open Project**.
3. Browse to `SimplePOS/SimplePOS/`.
4. Open the project named `SimplePOS`.
5. Confirm that the JDK and MySQL Connector/J library are configured.
6. Run the project.

The application starts with the login window.

## 7. Sample Login Accounts

The supplied SQL file includes the following sample accounts:

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Cashier | `Promesse` | `prom123` |

These are demonstration credentials from the submitted database dump. They may be changed or deleted after importing the database.

## 8. Running the Packaged Application

A packaged JAR is included in the project:

```text
SimplePOS/SimplePOS/dist/SimplePOS.jar
```

The distribution also includes the JDBC driver in `dist/lib/`.

After configuring and starting the database, the application can be launched from the `dist` directory using:

```bash
java -jar SimplePOS.jar
```

If the JAR cannot find the database driver or connect to the database, verify the distribution classpath, JDBC driver, and database connection settings.

## 9. Typical Application Workflow

### Administrator workflow
1. Log in using an administrator account.
2. Open **Products & Stock** to add, search, update, or delete products.
3. Open **Users** to manage administrator and cashier accounts.
4. Open **Sales & Reports** to review transactions, daily sales, and top-selling products.
5. Log out when finished.

### Cashier workflow
1. Log in using a cashier account.
2. Search for a product by name or code.
3. Select the product and enter the required quantity.
4. Add the product to the cart.
5. Update or remove cart items if necessary.
6. Review the total and enter the amount received.
7. Complete checkout.
8. Review the generated receipt and any low-stock warning.
9. Log out when finished.

## 10. Important Notes

- The application expects the database to be available locally at `localhost:3306` unless the JDBC URL is changed.
- The supplied database uses Rwandan francs (Rwf) in the application's displayed amounts.
- The project includes a packaged JAR and its JDBC driver under the `dist` directory.
- The supplied source currently stores and compares user passwords as plain text. This is not suitable for production use. Password hashing and stronger credential handling should be implemented before deploying the application in a real business environment.
- No automated test source files are included in the submitted project archive.

## 11. Conclusion

SimplePOS provides a desktop-based solution for basic retail point-of-sale operations. By combining user authentication, product and inventory management, cashier checkout, receipt generation, and sales reporting in one application, it supports the main activities involved in recording and managing shop sales.

The project demonstrates the use of Java Swing for desktop application development, JDBC for database interaction, and a relational database for persistent storage.
