# CorpStock

A Java Swing desktop inventory management app built with Maven and backed by XAMPP MySQL.

## Features
- Firm registration, login, and mandatory first-time password updates for staff
- Role-based access control (`Admin`, `Inventory Manager`, `Stock Clerk`, `Viewer`)
- Dashboard metrics (total products, stock value, low-stock count, recent movements)
- Product search, category filtering, and transactional `IN`/`OUT` stock movement logging
- Staff and firm profile management

## Stack
- Java (JDK 27), Swing (NetBeans), Maven (`maven-jar-plugin`, `maven-shade-plugin`)
- MySQL via XAMPP (`corpstock_db`) and `mysql-connector-j` 8.4.0

## Setup & Run
1. Start **MySQL** in XAMPP and import/create `corpstock_db` with your `firms`, `staff`, `products`, and `stock_movements` tables.
2. Check your database credentials in `DatabaseConnection.java`.
3. Build the shaded JAR:
   ```bash
   mvn clean package