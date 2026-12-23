# UniBank — Student-Friendly University Banking System

A KISS, beginner-friendly **Java Swing (`JFrame`) + MVC + SQLite JDBC** desktop banking simulator built with Maven so it opens and runs seamlessly in both **Apache NetBeans IDE** and **VS Code**.

## Project Architecture (MVC)

```text
src/main/java/edu/unibank/
├── Main.java                     # Entry point: initializes SQLite DB & opens LoginFrame on EDT
├── model/                        # MVC Models + JDBC DAOs (PreparedStatement)
│   ├── Student.java
│   ├── StudentLoan.java
│   ├── Transaction.java
│   ├── DatabaseManager.java      # Creates 3 SQLite tables & seeds demo accounts
│   ├── StudentDAO.java
│   ├── LoanDAO.java
│   └── TransactionDAO.java
├── controller/                   # MVC Controllers (banking rules, synchronized + JDBC commit/rollback)
│   ├── AppContext.java
│   ├── AuthController.java
│   ├── WalletController.java
│   ├── LoanController.java
│   ├── LedgerController.java
│   └── BankingException.java
├── view/                         # 4 Swing JFrame Screens (SwingWorker for non-blocking DB calls)
│   ├── LoginFrame.java           # Screen 1: Student Portal Login + Zero-Fee Registration
│   ├── DashboardFrame.java       # Screen 2: Balance, Monthly Budget JProgressBar, Deposit & P2P Transfer
│   ├── LoanCenterFrame.java      # Screen 3: 0% Semester Micro-Loan Application & Repayment
│   ├── LedgerFrame.java          # Screen 4: Clear Activity Ledger JTable with Category Filter
│   └── UIStyle.java
└── util/
    └── SecurityUtil.java         # SHA-256 salted PIN hashing
```

## Demo Student Accounts (filled initial values for the First Launch)

| Student ID | Name | PIN | Starting Balance | Notes |
| --- | --- | --- | --- | --- |
| `STU-1001` | Alex Rivera | `1234` | `RWF 450,000` | Has sample activity + 1 active loan |
| `STU-1002` | Maya Chen | `1234` | `RWF 320,000` | Great recipient for testing Peer Transfers |
| `STU-1003` | Jordan Patel | `1234` | `RWF 180,000` | Has 1 `OVERDUE` loan to test the overdue blocking rule |

## Currency and Existing Databases

All balances, budgets, loans, and ledger entries use whole RWF amounts stored as SQLite integers. Existing databases are migrated on startup without deleting account or transaction data. If an existing amount contains a fractional RWF value or is outside the supported integer range, startup stops with an error rather than silently rounding it.

## Opening & Running in Apache NetBeans IDE

1. Open **Apache NetBeans**.
2. Click **File -> Open Project...** and select this `unibank` folder (NetBeans detects `pom.xml` automatically).
3. Right-click the project -> **Build with Dependencies** (first time only).
4. Click the green **Run Project** button (or press `F6`).

## Opening & Running in VS Code

1. Open this `unibank` folder in VS Code (with the **Extension Pack for Java** installed).
2. Open `src/main/java/edu/unibank/Main.java` and click **Run**.

## Running the Portable Executable JAR (Phase 4)

After packaging (`mvn clean package`), launch the single self-contained JAR on Windows, macOS, or Linux:

```bash
java -jar target/unibank-1.0.0.jar
```
