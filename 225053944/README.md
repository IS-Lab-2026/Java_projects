# ClubConnect

ClubConnect is a Java Swing desktop application built to replace paper sign-up sheets during university orientation. Freshmen can browse active campus clubs and submit their contact info once, club leaders can manage their sign-up list and export it to CSV, and Student Affairs can add or toggle clubs as needed.

All data is stored in a local MySQL database.

Built by Bakunzi Egide (`225053944`).

---

## What it does

The app is split into three tabs:

- **Incoming Freshmen (Directory & Sign-Up)** — Search active clubs by name, category, or keyword, read the club's mission and meeting schedule, and register with a full name, international WhatsApp number (e.g. `+250788123456`), university email, and academic program. Inputs are validated and duplicate sign-ups for the same club are blocked.
- **Club Leaders (Admin & Export)** — Pick a club from the dropdown and unlock its roster with a password (demo password for the sample clubs is `admin123`). From there, leaders can view all sign-ups, mark students as onboarded (or pending), and export the list as a `.csv` file to their Desktop.
- **Student Affairs (Campus Oversight)** — Shows quick totals for clubs and student leads, lets admins approve/add new clubs, and lets them switch existing clubs between Active and Inactive.

---

## Project layout

```text
225053944/
├── pom.xml
├── database/
│   └── clubconnect_schema.sql
└── src/
    └── main/
        └── java/
            └── com/
                └── mycompany/
                    └── clubconnect/
                        ├── Club.java
                        ├── DataStore.java
                        ├── Main.java
                        ├── MainFrame.java
                        └── StudentLead.java
```

---

## Requirements

- JDK 17 or newer
- Apache Maven (or Apache NetBeans, which includes Maven)
- MySQL Server (MySQL Workbench makes setup easiest)

---

## How to run it

Note: Since this is a desktop Swing app, it needs to be downloaded and run locally (it won't run directly inside the GitHub browser view).

### 1. Set up the database

1. Open **MySQL Workbench** and connect to your local MySQL server.
2. Open `database/clubconnect_schema.sql` and run the whole script (click the lightning bolt icon).
3. You should see a new `clubconnect_db` database with two tables (`clubs` and `student_leads`) and 5 sample clubs already added.

### 2. Run the project

**Option A — Apache NetBeans**
1. Open NetBeans and go to **File → Open Project...**
2. Select the `225053944` folder and open it.
3. Let Maven download the MySQL driver (`mysql-connector-j`) if prompted, or right-click the project and click **Clean and Build**.
4. Press **F6** (Run Project).

**Option B — Terminal (Maven)**
```bash
cd 225053944
mvn compile exec:java -Dexec.mainClass="com.mycompany.clubconnect.Main"
```

### 3. Add your MySQL password

On the first run, the app creates a config file in your home directory so passwords never get committed to GitHub:

- **Linux / macOS:** `~/ClubConnectData/db.properties`
- **Windows:** `C:\Users\<your-name>\ClubConnectData\db.properties`

If your MySQL `root` user has a password, the app will tell you it couldn't connect and point you to that file. Open it, add your password after `db.password=`, save, and run the app again:

```properties
db.url=jdbc:mysql://localhost:3306/clubconnect_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=your_mysql_password
```

*(Change `db.user` or the port in `db.url` if your local MySQL setup uses something different.)*

---

## Notes & Troubleshooting

- **Demo password:** All 5 pre-loaded sample clubs use `admin123` on the Club Leaders tab.
- **CSV export location:** Exported rosters save to your `Desktop` folder (falls back to your home folder if Desktop doesn't exist).
- **Connection errors:** Make sure the MySQL service is running, `clubconnect_db` exists, and `db.password` in `~/ClubConnectData/db.properties` matches your local MySQL password.
- **Main class error in NetBeans:** If NetBeans complains it can't find `Main`, right-click the project → **Properties → Run** and set **Main Class** to `com.mycompany.clubconnect.Main`.
