# My Library

A Java Swing desktop application for borrowing books, recording returns, and viewing current availability and loan history. It follows MVC: `model` holds the library entities, `view` builds the Swing screens, `controller` handles user actions and validation, and `data` persists state in MySQL.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer
- MySQL Server 8.0 or newer

## Set up MySQL

1. Start MySQL Server and connect to it in MySQL Workbench.
2. Open `LibraryDatabase.sql` in Workbench and execute it. This creates the `library_tracker` database, the tables, and the starter books.
3. Configure the database connection in the environment where you run the app:

   - `LIBRARY_DB_USER` (required): a MySQL account that can access `library_tracker`
   - `LIBRARY_DB_PASSWORD` (optional): that account's password; leave unset if the account has no password
   - `LIBRARY_DB_URL` (optional): defaults to `jdbc:mysql://localhost:3306/library_tracker`

The SQL script is for a fresh database. `CREATE TABLE IF NOT EXISTS` does not convert tables from the older schema; if you already created those tables, back up the database and migrate it before starting the app.

For example, in PowerShell:

```powershell
$env:LIBRARY_DB_USER = "root"
$env:LIBRARY_DB_PASSWORD = "your-local-mysql-password"
```

Use your own MySQL account rather than `root` for regular use. Do not commit credentials.

## Run

From this directory, run:

```text
mvn clean compile exec:java
```

The app connects to the MySQL `library_tracker` database. It creates any missing tables and seeds the starter catalog on first launch. Loan history, borrower names, and exact borrow/return timestamps remain saved between launches. The old SQLite file, if present, is not migrated or modified.

## Main screens

- **Welcome menu:** open the borrow/return form, check books and loan history, or close.
- **Borrow or return:** choose a book, enter a name, then borrow or return it. Borrowing requires a name.
- **Books & loan history:** see what is on the shelf, what is out, and the full loan history.
