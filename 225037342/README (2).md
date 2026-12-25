# Personal Expense Tracker

## 1. Project Overview
Personal Expense Tracker is a simple Java desktop application for recording and managing personal income and expenses. It saves records in MySQL so they remain available after the application closes.

## 2. Objectives
- Record income and expenses.
- Organize transactions by category.
- View transaction history.
- Calculate total income, total expenses, and balance.
- Edit or delete transactions.

## 3. Technologies
- Java and Java Swing
- JDBC (Java Database Connectivity)
- MySQL 8
- Apache NetBeans

## 4. MVC Architecture

| Part | Responsibility | Example classes |
|---|---|---|
| Model | Represents data and works with the database | `Transaction.java`, `TransactionModel.java`, `DBConnection.java` |
| View | Displays forms, buttons, tables, and summaries | `ExpenseTrackerView.java` |
| Controller | Handles user actions and connects View to Model | `ExpenseTrackerController.java` |
| Main | Starts the application | `Main.java` |

## 5. Suggested Project Structure

```text
PersonalExpenseTracker
├── README.md
├── database.sql
└── Source Packages
    └── personalexpensetracker
        ├── Main.java
        ├── DBConnection.java
        ├── Transaction.java
        ├── TransactionModel.java
        ├── ExpenseTrackerView.java
        └── ExpenseTrackerController.java
```

For this simple version, put all Java classes in the `personalexpensetracker` package. Each Java file should start with:

```java
package personalexpensetracker;
```

## 6. Database Setup
1. Start MySQL Server.
2. Open MySQL Command Line Client and sign in.
3. Run the SQL statements in `database.sql`.
4. Add MySQL Connector/J `.jar` to the project's **Classpath** in NetBeans.
5. Create `DBConnection.java` and enter your local MySQL username and password.

Database name: `personal_expense_tracker`

Tables:
- `categories`: stores income and expense categories.
- `transactions`: stores each income or expense record.

## 7. JDBC Connection Settings
Use this connection URL in `DBConnection.java`:

`jdbc:mysql://localhost:3306/personal_expense_tracker`

Use your own MySQL username and password. Do not share your password or upload it to a public repository.

## 8. How to Run
1. Open the project in NetBeans.
2. Confirm MySQL Server is running.
3. Confirm Connector/J appears under Libraries / Classpath.
4. Run `Main.java`.
5. Add a transaction and check that it is saved.
6. Close and reopen the application to confirm the record remains.

## 9. Example Calculation
**Balance = Total Income - Total Expenses**

Example:
- Total income: 200,000 RWF
- Total expenses: 75,000 RWF
- Balance: 125,000 RWF

## 10. Future Improvements
- Monthly reports.
- Search by date or category.
- Export reports to PDF or Excel.
- Secure user accounts.
- Charts for income and expenses.

## 11. Important Notes
This is an educational starter project. Validate user input, use prepared SQL statements, handle database errors, and store money using `DECIMAL` rather than floating-point values.
