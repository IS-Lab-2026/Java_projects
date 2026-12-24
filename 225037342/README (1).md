# Market Bridge

## 1. Project Overview

Market Bridge is a simple Java desktop application that connects farmers, suppliers and buyers.
It helps sellers share available products and helps buyers view products and contact sellers.

The application is built using Java Swing and follows the Model-View-Controller (MVC) architecture.
MySQL is used to store user accounts and product information.

## 2. Main Objectives

- Allow buyers and sellers to create accounts and log in.
- Allow buyers to view and search available products.
- Allow sellers to add product listings.
- Allow administrators to view and manage product listings.
- Store users and products in a database.

## 3. User Roles

### Buyer
- Register and log in.
- View and search available products.
- View seller contact information.

### Seller
- Register and log in.
- Add product information.
- View available products.

### Administrator
- Log in using an administrator account.
- View, add and delete product listings.

Public registration is for buyers and sellers only. Administrator accounts should be created and managed separately.

## 4. Technologies Used

- Java
- Java Swing
- MySQL
- MySQL Connector/J (JDBC driver)
- Apache NetBeans IDE

## 5. MVC Architecture

- **Model:** `User`, `UserModel`, `Product`, and `ProductModel` represent and manage application data.
- **View:** `LoginView`, `RegisterView`, and `MarketBridgeView` display the user interface.
- **Controller:** `LoginController`, `RegisterController`, and `MarketBridgeController` handle user actions.
- **Database connection:** `DBConnection` connects the Java application to MySQL.

For a larger project, database operations can be separated into DAO classes such as `UserDAO` and `ProductDAO`.

## 6. Database Setup

1. Install MySQL Server.
2. Open MySQL Workbench or the MySQL command line.
3. Run the SQL statements supplied with the project to create the database and tables.
4. Create a MySQL account for the application.
5. Update the database URL, username and password in `DBConnection.java`.
6. Add MySQL Connector/J to the Java project's Libraries.
7. Start MySQL and run `Main.java` from NetBeans.

Never publish a real database password in a public repository. Use secure password hashing before using this project with real accounts.

## 7. Database Tables

### users
Stores registered user accounts:
- `id`
- `full_name`
- `username`
- `password_hash`
- `role`

### products
Stores product listings:
- `id`
- `name`
- `category`
- `price`
- `quantity`
- `seller_name`
- `seller_phone`
- `seller_id`

Passwords should be stored as secure password hashes, not plain text.

## 8. How to Run

1. Open the MarketBridge project in NetBeans.
2. Make sure all Java files use the same package, for example `marketbridge`.
3. Add MySQL Connector/J to the project Libraries.
4. Start MySQL Server.
5. Create the database and tables.
6. Set the correct connection details in `DBConnection.java`.
7. Clean and Build the project.
8. Run `Main.java`.

## 9. Important Notes

- MySQL must be running before the application connects.
- The database name, username, password and port must match your MySQL setup.
- Validate product prices and quantities before saving.
- This is a learning project. Before public deployment, add secure password hashing, stronger validation, prepared statements, and proper administrator account management.

## 10. Future Improvements

- Add product images.
- Allow sellers to edit their listings.
- Add order and purchase request features.
- Add product availability status.
- Improve the interface design.
- Add secure authentication and account management.

## 11. Author

Project: Market Bridge  
Description: A simple platform connecting farmers, suppliers and buyers.
