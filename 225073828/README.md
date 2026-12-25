# Step Up Media Management System

Java Swing desktop app with a MySQL database (XAMPP).

## 1. Start the database
1. Open the XAMPP Control Panel. Press **Start** next to **Apache** and **MySQL**.
2. Open http://localhost/phpmyadmin in your browser.
3. Open the **Import** tab, choose `database/stepup_media.sql`, and press **Import** (or **Go**).
4. `stepup_media` appears on the left with 6 tables.

## 2. Run the app
**Quick way (Windows):** double-click `run.bat` (no NetBeans needed). You need the Java JDK, version 8 or newer.

**NetBeans (easiest):**
1. Unzip the project.
2. In NetBeans: **File > Open Project**, choose the `StepUpMedia` folder (it has a coffee-cup icon), press **Open Project**.
3. Press **F6** (or the green Run button). The login window opens.

The MySQL driver is already added under **Libraries**, so you do not need to add anything.
After **Clean and Build** (Shift+F11), NetBeans makes `dist/StepUpMedia.jar`. Keep the `dist/lib` folder next to it and you can run the program without NetBeans.

## 3. Accounts for testing
| User | Username | Password |
|---|---|---|
| Administrator | admin | admin123 |
| Content creator | creator | creator123 |
| Journalist | employee | employee123 |

## 4. If something goes wrong
| Problem | Fix |
|---|---|
| Cannot reach MySQL | Start MySQL in XAMPP |
| Database not found | Import the SQL file (step 1) |
| MySQL refused the password | Change `PASSWORD` in `Database.java` |
| MySQL uses another port, like 3307 | Change `3306` in `Database.java` |
| No suitable driver | Add the `.jar` from `lib` (NetBeans step 3) |

## 5. What each file does
| File | Job |
|---|---|
| Main | Starts the program |
| Database | Connects to XAMPP and runs SQL |
| LoginFrame, RegisterDialog | Login and new creator account |
| CreatorFrame | Submit videos, see status and payment |
| EmployeeFrame | Record hours, see salary |
| AdminFrame | Administrator window with 6 tabs |
| VideosPanel, PricesPanel, EmployeesPanel, SalariesPanel, PaymentsPanel, ReportPanel | One admin tab each |
| Salary | The salary formula |
| PasswordUtil | Hides passwords by hashing them |
| Ui | Shared helpers: messages, forms, currency |
