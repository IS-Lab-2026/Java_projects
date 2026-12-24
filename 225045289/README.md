
# PocketPlan

PocketPlan is an offline Java Swing personal wallet and budget assistant built using the Model-View-Controller (MVC) architecture and backed by a local SQLite SQL database via JDBC[cite: 11].

## Features

- Multi-user authentication with assigned PocketPlan IDs (e.g., `PP-1001`) and SHA-256 password hashing[cite: 14, 17]
- Isolated monthly budget plans, category limits, and expense histories across months and years[cite: 14, 15]
- Support for multiple currencies (`RWF`, `USD`, `EUR`, `KES`, `UGX`, `GBP`) and budget cycles (`Weekly`, `Bi-Weekly`, `Monthly`, `Yearly`)[cite: 16]
- Real-time wallet balance tracking, daily safe-to-spend calculations, spending threshold alerts, and savings goal estimates[cite: 15, 16]
- Full transaction history recording income additions, expenses, unidentified spending, and refunds with running balances[cite: 15, 16]

## Project Structure

```text
PocketPlan-SQLite/
├── .vscode/
│   └── settings.json
├── database/
│   └── schema.sql
├── lib/
│   └── sqlite-jdbc-3.55.0.0.jar
├── src/
│   ├── Main.java
│   ├── controller/
│   │   └── BudgetController.java
│   ├── model/
│   │   ├── BudgetModel.java
│   │   ├── Expense.java
│   │   ├── TransactionRecord.java
│   │   └── UserAccount.java
│   └── view/
│       └── BudgetView.java
├── .gitignore
└── README.md
```[cite: 10, 11]

## Requirements

- Java Development Kit (JDK)
- Visual Studio Code with the **Extension Pack for Java**[cite: 11]
- **sqlite-jdbc** driver JAR (`org.xerial:sqlite-jdbc`) placed in `lib/`[cite: 11]

## Setup & Running in VS Code

1. Download the `sqlite-jdbc-3.55.0.0.jar` driver from Maven Central (`org.xerial:sqlite-jdbc`).
2. Create the `lib/` folder at the root of the project if it does not already exist, and place the downloaded `.jar` file inside it.
3. Open the `PocketPlan-SQLite` folder in VS Code. The included `.vscode/settings.json` automatically loads all JAR files inside `lib/`.
4. Open `src/Main.java` and press **F5** (or click **Run**) to launch the application.[cite: 11]

## Database

PocketPlan automatically initializes an SQLite database on first run using JDBC and creates the required tables (`users`, `month_plans`, `expenses`, and `transactions`)[cite: 11, 13]:

- **Windows:** `C:\Users\<YourUsername>\PocketPlanData\pocketplan.db`[cite: 11, 16]
- **macOS / Linux:** `~/PocketPlanData/pocketplan.db`[cite: 11, 16]

The reference SQL table definitions are included in `database/schema.sql`[cite: 13].

### Exporting the Database

To include a readable SQL snapshot of your database in this repository:

1. Close the running PocketPlan application.
2. Copy `pocketplan.db` from `PocketPlanData/` to a temporary location.
3. Open the copy in **DB Browser for SQLite** (or a SQLite VS Code extension) and select **File > Export > Database to SQL file**, saving it as `database/pocketplan_export.sql`.
4. Remove or replace any personal emails or sensitive data before committing to GitHub.

## Notes for Git

- Compiled `.class` files are generated automatically in `bin/` (configured via `"java.project.outputPath": "bin"` in `.vscode/settings.json`).
- Exclude `bin/` and SQLite journal files (`*.db-journal`, `*.db-wal`, `*.db-shm`) using `.gitignore`.
