# How UniBank Works — Beginner's Study Guide

Welcome! If the project looks big at first glance, don't worry — every file in **UniBank** has **one small, clear job**. This guide explains the whole application in plain English so you can read the code comfortably, customize it, and explain every part in a class demo or viva.

---

## 1. The Big Picture: What Is MVC?

UniBank uses **MVC (Model – View – Controller)**, the standard way developers keep code organized instead of dumping everything into one giant 1,500-line file.

Think of UniBank like a **campus cafeteria**:

| MVC Layer | Cafeteria Analogy | Package in UniBank | Job in UniBank |
| --- | --- | --- | --- |
| **View** | Dining area & menu (what the student sees and clicks) | `edu.unibank.view` | The 4 Swing `JFrame` windows (`LoginFrame`, `DashboardFrame`, `LoanCenterFrame`, `LedgerFrame`). **Zero SQL lives here.** |
| **Controller** | Staff enforcing rules & coordinating orders | `edu.unibank.controller` | Checks banking rules (valid PIN? enough balance? any overdue loans?) and runs safe database transactions. |
| **Model** | Pantry, recipes & storage shelves | `edu.unibank.model` | Plain Java data objects (`Student`, `StudentLoan`, `Transaction`) and **DAO** classes that talk to SQLite. |

```mermaid
flowchart LR
    V["View (JFrame Screens)\nLogin / Dashboard / Loans / Ledger"]
    C["Controller (Banking Rules)\nAuth / Wallet / Loan / Ledger"]
    D["Model + DAO (SQLite JDBC)\nStudentDAO / LoanDAO / TransactionDAO"]
    DB[("unibank.db\n3 SQLite Tables")]

    V -- "1. User clicks button (SwingWorker)" --> C
    C -- "2. Checks rules & runs SQL" --> D
    D -- "3. PreparedStatement queries" --> DB
    DB -- "4. Result rows" --> D
    D -- "5. Java objects" --> C
    C -- "6. Updated balance / list" --> V
```

---

## 2. Recommended Reading Order (Start Here!)

If you want to learn the codebase in 20 minutes, read the files in this exact order:

### Step 1 — Startup & Wiring
1. **`Main.java`** (`edu.unibank`)
   - The front door (`public static void main`).
   - Sets the Windows/OS look and feel (`UIManager.setLookAndFeel(...)`).
   - Calls `dbManager.initializeDatabase()` to create `unibank.db` and insert the 3 demo students if the database is empty.
   - Creates `AppContext` (which wires all DAOs and Controllers together) and opens `LoginFrame` on Swing's UI thread (`SwingUtilities.invokeLater(...)`).

2. **`AppContext.java`** (`edu.unibank.controller`)
   - A tiny "toolbox" object that holds one shared instance of `AuthController`, `WalletController`, `LoanController`, and `LedgerController`, plus one shared `transactionLock` object.
   - Instead of creating controllers over and over inside every screen, we just pass `context` from one `JFrame` to the next!

### Step 2 — The Database & Models (`edu.unibank.model`)
3. **`DatabaseManager.java`**
   - Connects to SQLite via `jdbc:sqlite:unibank.db` (a single file created automatically in your project folder — no MySQL server to install!).
   - Creates the 3 tables:
     - `students`: stores `student_id`, `name`, `pin_hash`, `wallet_balance`, `monthly_budget`
     - `student_loans`: stores `loan_id`, `student_id`, `purpose`, `amount`, `semester_due_date`, `status` (`ACTIVE`, `REPAID`, or `OVERDUE`)
     - `transactions`: stores `record_id`, `student_id`, `category`, `amount`, `description`, `timestamp`
   - Seeds 3 demo students (`STU-1001`, `STU-1002`, `STU-1003`) the very first time you run the app.

4. **`Student.java`, `StudentLoan.java`, `Transaction.java`**
   - Simple "container" classes (POJOs) representing one row from each table.
   - Notice we use `BigDecimal` instead of `double` for money in Java because `double` can cause tiny rounding glitches (like `0.1 + 0.2 = 0.30000000000000004`).

5. **`StudentDAO.java`, `LoanDAO.java`, `TransactionDAO.java`**
   - **DAO** stands for **Data Access Object**.
   - Every SQL query (`SELECT`, `INSERT`, `UPDATE`) lives strictly inside these 3 files.
   - Every query uses `PreparedStatement` with `?` placeholders (never `"SELECT ... WHERE id = '" + input + "'"`) to completely block SQL injection.

### Step 3 — Security & Business Rules (`edu.unibank.util` & `edu.unibank.controller`)
6. **`SecurityUtil.java`**
   - Never saves a raw PIN like `"1234"` in the database!
   - Combines a salt + the student's ID + the PIN, then hashes it with **SHA-256** (`MessageDigest`) into a 64-character hex fingerprint.
   - When logging in, it hashes the typed PIN the same way and compares the two hashes securely using `MessageDigest.isEqual(...)`.

7. **`BankingException.java`**
   - A tiny custom exception so Controllers can throw clean, readable messages like `"Transfer declined to prevent overdraft fees..."` and the View can show them directly in a `JOptionPane` popup.

8. **`AuthController.java`**
   - `login(studentId, pin)`: looks up the student in `StudentDAO` and verifies the hashed PIN.
   - `registerStudent(...)`: validates fields, checks the Student ID isn't taken, hashes the PIN, and creates a new RWF 0-fee student account.

9. **`WalletController.java`**
   - `loadWalletSummary(studentId)`: loads the student's current balance AND sums this month's outgoing spending for the Dashboard progress bar.
   - `deposit(...)`: adds money + logs a `DEPOSIT` transaction atomically.
   - `transferToPeer(...)`: enforces the **no-overdraft rule**, deducts from sender, credits recipient, and logs both `TRANSFER_OUT` and `TRANSFER_IN` inside one atomic JDBC transaction.

10. **`LoanController.java`**
    - `applyForMicroLoan(...)`: checks the RWF 500,000 cap and verifies `loanDAO.hasOverdueLoan(...)` is `false`. If eligible, inserts the loan, adds the cash to the student's wallet, and logs `LOAN_DISBURSEMENT` atomically.
    - `repayLoan(...)`: verifies enough wallet balance, deducts the loan amount, changes status to `REPAID`, and logs `LOAN_REPAYMENT`.

11. **`LedgerController.java`**
    - Loads a student's transaction history, optionally filtered by `ALL`, `DEPOSIT`, `TRANSFER`, or `LOAN`.

### Step 4 — The 4 Swing Screens (`edu.unibank.view`)
12. **`UIStyle.java`**
    - Keeps all colors (`NAVY`, `TEAL`, `BG_LIGHT`), fonts (`TITLE_FONT`, `BALANCE_FONT`), currency formatting (`RWF 450,000`), and styled buttons (`primaryButton`, `accentButton`, `cardPanel`) in one place so all 4 windows match.

13. **`LoginFrame.java`** (Screen 1 — `700 x 620`)
    - Uses `JPasswordField` so typed PIN digits appear as dots (`••••`) and clears the `char[]` array from memory after login (`Arrays.fill(pin, '\0')`).
    - Includes a "New Student? Open Zero-Fee Account" dialog.

14. **`DashboardFrame.java`** (Screen 2 — `960 x 680`)
    - Shows the wallet balance card, the `JProgressBar` monthly budget tracker (green under 75%, amber 75–99%, red at 100%+), and 4 big action buttons.

15. **`LoanCenterFrame.java`** (Screen 3 — `980 x 700`)
    - Top card: apply for a 0% study advance (purpose dropdown, amount, semester due date).
    - Bottom card: `JTable` showing all loans + **Repay Selected Loan** button.

16. **`LedgerFrame.java`** (Screen 4 — `1020 x 680`)
    - `JTable` with plain-language descriptions, a category filter dropdown, and a custom cell renderer that colors credits green (`+RWF 550,000`) and debits red (`-RWF 65,000`).

---

## 3. Tracing One Real Action Step by Step

What actually happens when **Alex (`STU-1001`)** sends **RWF 50,000** to **Maya (`STU-1002`)**?

```mermaid
sequenceDiagram
    actor User as Alex (STU-1001)
    participant UI as DashboardFrame (EDT)
    participant Worker as SwingWorker (Background Thread)
    participant Ctrl as WalletController
    participant DB as SQLite (unibank.db)

    User->>UI: Clicks "Campus Peer Transfer" (RWF 50,000 to STU-1002)
    UI->>UI: Disables button & starts SwingWorker
    UI->>Worker: doInBackground()
    Worker->>Ctrl: transferToPeer("STU-1001", "STU-1002", 50000)
    Ctrl->>Ctrl: synchronized (transactionLock)
    Ctrl->>DB: conn.setAutoCommit(false)
    Ctrl->>DB: Check Alex balance (RWF 450,000 >= RWF 50,000? YES!)
    Ctrl->>DB: UPDATE Alex -> RWF 400,000, Maya -> RWF 370,000
    Ctrl->>DB: INSERT TRANSFER_OUT & TRANSFER_IN
    Ctrl->>DB: conn.commit()
    Ctrl-->>Worker: Returns updated Student
    Worker->>UI: done() runs back on EDT
    UI->>UI: Re-enables button, refreshes balance (RWF 400,000), shows popup
```

**Why is this rock solid?**
- If Alex only had RWF 20,000, `WalletController` throws a `BankingException`, the `catch` block runs `conn.rollback()`, and **neither account changes**.
- If the power went out halfway between deducting Alex and paying Maya, SQLite rolls back the uncommitted transaction so money can never vanish into thin air!

---

## 4. The 5 Enterprise Java Pillars Explained Simply

Your proposal highlights 5 reasons real banks trust Java. Here is exactly where to point if your instructor asks to see them in the code:

| Pillar | Plain-English Meaning | Exact Place in UniBank Code |
| --- | --- | --- |
| **1. Security & Memory Safety** | Mask PINs, hash passwords, block SQL injection. | `JPasswordField` in `LoginFrame.java`, SHA-256 hashing in `SecurityUtil.java`, `PreparedStatement` in all 3 `DAO` classes. |
| **2. Concurrency** | Never freeze the window while talking to the DB; never corrupt balances if two transfers happen at once. | `SwingWorker` in all 4 `*Frame.java` views; `synchronized (transactionLock)` in `WalletController.java` and `LoanController.java`. |
| **3. Generational Compatibility** | Stick to standard Java libraries so it keeps working for years. | Pure `javax.swing` + `java.sql`, compiled for Java 17 LTS (`pom.xml`). |
| **4. Enterprise Ecosystem** | Separate UI from DB (DAO pattern) and use ACID transactions. | `model/*DAO.java` + `conn.setAutoCommit(false)`, `conn.commit()`, `conn.rollback()` in `WalletController` & `LoanController`. |
| **5. Platform Independence** | One `.jar` runs on Windows, macOS, and Linux. | `maven-shade-plugin` in `pom.xml` builds `target/unibank-1.0.0.jar`. |

---

## 5. How to Customize UniBank Yourself (Quick Cheat Sheet)

- **Change window sizes**: Look at the bottom of `initUI()` in any `*Frame.java` file:
  ```java
  setMinimumSize(new Dimension(840, 600));
  setSize(960, 680);           // <-- Width x Height in pixels
  setLocationRelativeTo(null); // <-- Centers the window on screen
  ```
- **Change colors or font sizes**: Edit the constants at the top of `UIStyle.java`.
- **Change the maximum micro-loan amount**: Edit `MAX_MICRO_LOAN` at the top of `LoanController.java` (currently `500000` RWF).
- **Reset the database back to fresh demo data**: Close UniBank, delete the `unibank.db` file in the project root folder, and run the app again — `DatabaseManager` recreates everything automatically!
- **Run the automated tests**: In NetBeans, right-click the **UniBank** project -> **Test** (runs all 4 JUnit 5 tests in `UniBankTest.java` using a temporary test database so your real `unibank.db` is untouched).

---

## 6. Likely Instructor Questions & Short Answers

1. **Why did you use `SwingWorker` instead of calling the database directly inside the button click?**  
   *Answer:* Swing runs all drawing and button clicks on a single thread (the Event Dispatch Thread). Running SQL directly on it freezes the window; `SwingWorker` runs the database query in the background and updates labels safely in `done()`.
2. **Why `BigDecimal` instead of `double` for balances?**  
   *Answer:* Floating-point `double` introduces binary rounding errors in currency math; `BigDecimal` guarantees exact 2-decimal cent precision.
3. **What happens if a transfer fails halfway through?**  
   *Answer:* Because `conn.setAutoCommit(false)` is set before the `UPDATE` statements, any exception triggers `conn.rollback()`, leaving both student balances untouched.
4. **Why is there no SQL inside `DashboardFrame` or `LoanCenterFrame`?**  
   *Answer:* That's MVC + DAO separation: Views only handle display and user events, Controllers enforce banking rules, and DAOs handle SQL. It makes bugs much easier to isolate and lets us unit-test all banking rules in `UniBankTest` without launching a GUI.
5. **Why SQLite instead of MySQL?**  
   *Answer:* SQLite still uses standard relational SQL and JDBC `PreparedStatement`/transactions, while storing the entire database in a single local `unibank.db` file with zero server installation (KISS).
6. **How do you test the overdue loan rule during a demo?**  
   *Answer:* Sign in as `STU-1003` (Jordan Patel, PIN `1234`), open the Micro-Loan Center, and try applying for a loan — it gets blocked because of the existing `OVERDUE` loan. Then select that overdue loan, click **Repay Selected Loan**, and apply again — it now succeeds immediately!
