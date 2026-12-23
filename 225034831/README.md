# Ikimina Manager

A savings-group (*ikimina*) manager written in Java with the **MVC pattern**. It has two front ends
that share the same model and controllers:

- a **desktop app** (Swing), and
- an **Android app** (Android Studio project in `android/`).

Licensed under the MIT License.

## MVC design

| Layer | Package | Job |
| --- | --- | --- |
| Model | `ikimina.model` | Data classes (`Member`, `Contribution`, `Loan`, `Repayment`, `Fine`, `Role`) and `Ledger`, which holds all business rules (loan limits, interest, fines, payouts) and saves data to a file. No screens, no user input. |
| Controller | `ikimina.controller` | Turns what the user typed into numbers and dates, checks who is allowed to do what, calls the model, and reports errors. `Controllers` wires everything together. |
| View | `ikimina.view.swing` (desktop), `ikimina.android` (Android) | Draws screens, passes clicks and text to the controllers, shows what they return. Views never touch the model directly. |

```
View (Swing / Android)  -->  Controller  -->  Model (Ledger)  -->  data file
        ^                        |
        +---- data / messages ---+
```

Because the model and controllers contain no UI code, both front ends reuse them unchanged and
`ControllerTest` can test all the rules without opening a window.

## Project layout
```
src/ikimina/App.java                     desktop entry point
src/ikimina/model/                       MODEL
src/ikimina/controller/                  CONTROLLERS
src/ikimina/view/swing/                  VIEWS (desktop)
test/ikimina/ControllerTest.java         automated checks (40)
android/                                 Android Studio project (VIEWS for phones)
  app/src/main/java/ikimina/model        copy of src/ikimina/model
  app/src/main/java/ikimina/controller   copy of src/ikimina/controller
  app/src/main/java/ikimina/android      Android screens
```
If you change `model` or `controller`, copy them again into the Android project:
```bash
rm -rf android/app/src/main/java/ikimina/model android/app/src/main/java/ikimina/controller
cp -r src/ikimina/model src/ikimina/controller android/app/src/main/java/ikimina/
```

## Desktop: build and run (JDK 17+)
```bash
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out ikimina.App
```
Or `java -jar ikimina.jar`. In VS Code, open the project folder, open `src/ikimina/App.java` and click Run.

First login: **admin / admin123**.

## Tests
```bash
mkdir -p out-test
javac -d out-test -cp out test/ikimina/ControllerTest.java
java -cp out:out-test ikimina.ControllerTest      # on Windows use ; instead of :
```

## Android: build and run
1. Install Android Studio (Jellyfish 2023.3.1 or newer). It brings its own JDK 17 and Android SDK.
2. **File > Open**, choose the `android` folder, and let Gradle sync (needs internet the first time).
3. Start an emulator (Android 8.0 / API 26 or newer) or plug in a phone with USB debugging, then press **Run**.
4. Log in with **admin / admin123**.

The Android screens are plain Activities built in code, with no third-party libraries.
Dates are typed as `YYYY-MM-DD`.

## Roles
| Role | Can do |
| --- | --- |
| Admin | Everything, including adding and deactivating members |
| Treasurer | Contributions, loans, repayments, fines, reports |
| Member | View own statement only |

## Business rules
- Loan interest is flat: total due = principal x (1 + rate/100).
- A loan cannot exceed cash available (contributions + repayments + paid fines - money already lent).
- A member can hold only one unpaid loan at a time.
- "Fine overdue loans" adds a fine (500 per late month) once per overdue month, per loan.
- Payout = own contributions + share of profit (interest earned + fines paid, split in proportion
  to contributions) - any unpaid loan balance.

## Data
Desktop: `~/.ikimina/data.ser`. Android: the app's private storage. Passwords are stored as SHA-256 hashes.
Data saved by the first (pre-MVC) version cannot be read by this version and is replaced by a fresh file.

## License
MIT. See `LICENSE`.

## New in this version
- **Dashboard** (admin/treasurer): KPI tiles and three charts (contributions per month, loans issued vs repaid, top savers).
- **Loan eligibility score** (0-100): saving consistency, repayment record and fines decide a level (EXCELLENT/GOOD/FAIR/LOW) and a recommended maximum loan. The Loans tab warns when a loan exceeds it.
- **Kinyarwanda / English switch** on the login screen and the top bar; the choice is remembered. Kinyarwanda texts should be reviewed by a native speaker.
- **Interactive screens (desktop):** live search on every table, click a column header to sort, a status filter on loans, colour-coded loans (overdue red, due soon amber, paid green, active blue), coloured balances, a clickable alert banner for overdue loans, a loan calculator (slider + live interest, total and monthly cost), and charts you can hover and click to see the transactions behind each bar.
- Packages: `ikimina.i18n` (translations) added next to `model`, `view`, `controller`.
- Tests: `java -cp out:out-test ikimina.ControllerTest` (70+ checks).

Note: data saved by the older version cannot be read; the app starts with an empty ledger (delete `~/.ikimina` if it complains). Default login: admin / admin123.

## Database (XAMPP / MySQL)
The desktop app stores its data in a MySQL database (database `ikimina`). It needs XAMPP only if you want the database; without it the program still runs with a local file.
1. Install XAMPP (https://www.apachefriends.org) and, in the XAMPP Control Panel, press **Start** next to **MySQL**.
2. Download the JDBC driver (`.jar`) and put it in the `lib` folder (see `lib/README.txt`).
3. Run the program. It creates the database and the tables by itself (`Database/ikimina.sql` shows them) and imports any old `data.ser` data on first start.
4. Look at the data in phpMyAdmin: http://localhost/phpmyadmin > `ikimina`.
Settings (host, port, user, password) are in `~/.ikimina/db.properties` (XAMPP default: user `root`, empty password). The window title shows `[MySQL: ikimina ...]` when the database is in use and `[local file]` otherwise.
Design: `ikimina.db.Database` (JDBC) is the storage part of the MODEL; controllers and views are unchanged.
