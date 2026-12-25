# Tailoring Management System — Submission Package

## What to open in NetBeans
1. Extract the entire ZIP to a normal writable folder, for example `Documents\TailoringManagement_Submission_Package`.
2. Open **NetBeans 25**.
3. Choose **File → Open Project**.
4. Select the folder named **TailoringManagement_Submission_Package** — the folder that directly contains `pom.xml`. Do NOT select `src`, `src\main`, or an individual Java file.
5. Wait for Maven dependencies to load. Right-click the project → **Clean and Build**.
6. Run `src/main/java/com/mycompany/tailoringmanagement/GUI_main.java` or run the project main class `com.mycompany.tailoringmanagement.GUI_main`.

## What to open in XAMPP / browser
- Open XAMPP Control Panel and start **Apache** and **MySQL**. Keep the current port **3306**.
- In a browser, open `http://localhost/phpmyadmin`.
- Select **New**, create database `tailoring_management` if it does not exist.
- Select the database → **Import** → choose `database/tailoring_management.sql` from this extracted folder → **Import/Go**.
- The supplied import script is prepared for XAMPP MariaDB 10.4 and does not drop existing tables.

## Database login used by the Java application
The Java source uses database user `tailoring_app` and reads its password from the Windows environment variable `TAILORING_DB_PASSWORD`. A database administrator must create that account and grant it access once. In phpMyAdmin SQL tab (while signed in with an account allowed to create users), run the statements below, replacing `CHOOSE_A_PASSWORD` with a password you choose:

```sql
CREATE USER IF NOT EXISTS 'tailoring_app'@'localhost' IDENTIFIED BY 'CHOOSE_A_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON tailoring_management.* TO 'tailoring_app'@'localhost';
FLUSH PRIVILEGES;
```

Then set the environment variable in Windows PowerShell for the current terminal (replace the value):

```powershell
$env:TAILORING_DB_PASSWORD = 'CHOOSE_A_PASSWORD'
```

Open NetBeans from that same PowerShell window if you want it to inherit the variable. Alternatively, the computer administrator can configure the variable for your Windows account. Do not put database passwords into source code.

## Create the first application login and test connectivity
1. After database credentials are configured, right-click `AuthDAO.java` in NetBeans and choose **Run File**. Its setup prompt creates the first administrator account (username `admin`) if the `users` table is empty. Choose a password of at least 10 characters. If users already exist, it refuses to create another bootstrap account.
2. Run `TestConnection.java` from NetBeans to test the JDBC connection. If it reports a connection error, copy the exact message.

## Important folder guide
- `pom.xml` — Maven project file; this is why NetBeans must open the package root.
- `src/main/java/...` — Java source code and Swing `.form` GUI Builder files.
- `database/tailoring_management.sql` — MariaDB-compatible database setup script to import.
- `documentation/` — lecturer explanation, setup checklist, and project structure.

## Notes
- Do not open the `database` folder in NetBeans; import its SQL file through phpMyAdmin.
- Do not open `pom.xml` as a standalone file; open its containing project folder.
- The original MySQL 8 dump is retained as `ORIGINAL_...REFERENCE_ONLY.sql`; do not import it into XAMPP MariaDB 10.4.
