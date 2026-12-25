package model;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class BudgetModel {
    public static final String[] CATEGORIES = {
        "Food", "Transport", "Rent/Bills", "Data/Airtime", "Savings", "Unidentified", "Other"
    };

    public static final String[] CURRENCIES = {
        "RWF", "USD", "EUR", "KES", "UGX", "GBP"
    };

    public static final String[] TIME_FRAMES = {
        "Weekly", "Bi-Weekly", "Monthly", "Yearly"
    };

    public static final String[] MONTH_NAMES = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public static class MonthPlan {
        public final String yearMonth;
        public double income;
        public double savingsGoal;
        public final Map<String, Double> limits = new LinkedHashMap<>();

        public MonthPlan(String yearMonth, double income, double savingsGoal) {
            this.yearMonth = yearMonth;
            this.income = income;
            this.savingsGoal = savingsGoal;
            for (String cat : CATEGORIES) {
                limits.put(cat, 0.0);
            }
        }
    }

    public static class MonthlyStatusRow {
        public final String yearMonth;
        public final double income;
        public final double spent;
        public final double remaining;
        public final String status;

        public MonthlyStatusRow(String yearMonth, double income, double spent, double remaining, String status) {
            this.yearMonth = yearMonth;
            this.income = income;
            this.spent = spent;
            this.remaining = remaining;
            this.status = status;
        }
    }

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final String dbUrl;

    private final Map<String, MonthPlan> monthPlans = new LinkedHashMap<>();
    private final List<Expense> currentExpenses = new ArrayList<>();
    private final List<TransactionRecord> currentTransactions = new ArrayList<>();

    private UserAccount activeUser;
    private int selectedYear;
    private int selectedMonth;

    public BudgetModel() {
        File dataDir = new File(System.getProperty("user.home"), "PocketPlanData");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        File dbFile = new File(dataDir, "pocketplan.db");
        this.dbUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();

        LocalDate now = LocalDate.now();
        this.selectedYear = now.getYear();
        this.selectedMonth = now.getMonthValue();
        initDatabase();
    }

    private Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private void initDatabase() {
        String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "pocket_plan_id TEXT PRIMARY KEY, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "wallet_balance REAL NOT NULL, " +
                "currency TEXT NOT NULL, " +
                "time_frame TEXT NOT NULL, " +
                "total_period_days INTEGER NOT NULL, " +
                "days_left INTEGER NOT NULL, " +
                "period_income REAL NOT NULL, " +
                "savings_goal REAL NOT NULL, " +
                "limit_food REAL NOT NULL DEFAULT 0, " +
                "limit_transport REAL NOT NULL DEFAULT 0, " +
                "limit_rent_bills REAL NOT NULL DEFAULT 0, " +
                "limit_data_airtime REAL NOT NULL DEFAULT 0, " +
                "limit_savings REAL NOT NULL DEFAULT 0, " +
                "limit_unidentified REAL NOT NULL DEFAULT 0, " +
                "limit_other REAL NOT NULL DEFAULT 0);";

        String createMonthPlans = "CREATE TABLE IF NOT EXISTS month_plans (" +
                "pocket_plan_id TEXT NOT NULL, " +
                "year_month TEXT NOT NULL, " +
                "income REAL NOT NULL, " +
                "savings_goal REAL NOT NULL, " +
                "limit_food REAL NOT NULL DEFAULT 0, " +
                "limit_transport REAL NOT NULL DEFAULT 0, " +
                "limit_rent_bills REAL NOT NULL DEFAULT 0, " +
                "limit_data_airtime REAL NOT NULL DEFAULT 0, " +
                "limit_savings REAL NOT NULL DEFAULT 0, " +
                "limit_unidentified REAL NOT NULL DEFAULT 0, " +
                "limit_other REAL NOT NULL DEFAULT 0, " +
                "PRIMARY KEY (pocket_plan_id, year_month), " +
                "FOREIGN KEY (pocket_plan_id) REFERENCES users(pocket_plan_id) ON DELETE CASCADE);";

        String createExpenses = "CREATE TABLE IF NOT EXISTS expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pocket_plan_id TEXT NOT NULL, " +
                "year_month TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "amount REAL NOT NULL, " +
                "expense_date TEXT NOT NULL, " +
                "FOREIGN KEY (pocket_plan_id) REFERENCES users(pocket_plan_id) ON DELETE CASCADE);";

        String createTransactions = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pocket_plan_id TEXT NOT NULL, " +
                "year_month TEXT NOT NULL, " +
                "timestamp TEXT NOT NULL, " +
                "tx_type TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "amount REAL NOT NULL, " +
                "balance_after REAL NOT NULL, " +
                "FOREIGN KEY (pocket_plan_id) REFERENCES users(pocket_plan_id) ON DELETE CASCADE);";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createMonthPlans);
            stmt.execute(createExpenses);
            stmt.execute(createTransactions);
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    public static int getDefaultDaysForTimeFrame(String frame) {
        if (frame == null) return 30;
        switch (frame) {
            case "Weekly": return 7;
            case "Bi-Weekly": return 14;
            case "Yearly": return 365;
            case "Monthly":
            default: return 30;
        }
    }

    public static String formatYearMonth(int year, int month) {
        return String.format("%04d-%02d", year, month);
    }

    public int getSelectedYear() { return selectedYear; }
    public int getSelectedMonth() { return selectedMonth; }
    public String getSelectedYearMonth() { return formatYearMonth(selectedYear, selectedMonth); }

    public void selectYearMonth(int year, int month) {
        this.selectedYear = year;
        this.selectedMonth = Math.max(1, Math.min(12, month));
        if (activeUser != null) {
            ensureMonthPlanExists(getSelectedYearMonth(), activeUser.getPeriodIncome(), activeUser.getSavingsGoal(), activeUser.copyCategoryLimits());
            loadCurrentUserExpenses();
            loadCurrentUserTransactions();
        }
    }

    public void startNextMonth() {
        if (activeUser == null) return;

        int nextY = selectedYear;
        int nextM = selectedMonth + 1;
        if (nextM > 12) {
            nextM = 1;
            nextY++;
        }

        String prevYm = getSelectedYearMonth();
        MonthPlan prevPlan = monthPlans.get(prevYm);
        double carryIncome = prevPlan != null ? prevPlan.income : activeUser.getPeriodIncome();
        double carryGoal = prevPlan != null ? prevPlan.savingsGoal : activeUser.getSavingsGoal();
        Map<String, Double> carryLimits = prevPlan != null ? new LinkedHashMap<>(prevPlan.limits) : activeUser.copyCategoryLimits();

        this.selectedYear = nextY;
        this.selectedMonth = nextM;
        String newYm = getSelectedYearMonth();

        ensureMonthPlanExists(newYm, carryIncome, carryGoal, carryLimits);
        loadCurrentUserExpenses();
        loadCurrentUserTransactions();
    }

    private void ensureMonthPlanExists(String ym, double defaultIncome, double defaultGoal, Map<String, Double> defaultLimits) {
        if (!monthPlans.containsKey(ym)) {
            MonthPlan mp = new MonthPlan(ym, defaultIncome, defaultGoal);
            mp.limits.putAll(defaultLimits);
            monthPlans.put(ym, mp);
            saveMonthPlanToDb(mp);
        }
    }

    public UserAccount getActiveUser() { return activeUser; }
    public boolean isLoggedIn() { return activeUser != null; }

    public void logout() {
        activeUser = null;
        monthPlans.clear();
        currentExpenses.clear();
        currentTransactions.clear();
    }

    private String generateNextUserId(Connection conn) throws SQLException {
        int maxNum = 1000;
        String sql = "SELECT pocket_plan_id FROM users";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null && id.startsWith("PP-")) {
                    try {
                        int num = Integer.parseInt(id.substring(3));
                        if (num > maxNum) maxNum = num;
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return "PP-" + (maxNum + 1);
    }

    public String signUp(String fullName, String email, String password, double initialIncomeAndWallet) {
        String cleanName = (fullName == null) ? "" : fullName.trim();
        String cleanEmail = (email == null) ? "" : email.trim().toLowerCase();
        String cleanPass = (password == null) ? "" : password;

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || cleanPass.length() < 4) {
            return "ERROR: Enter your full name, a valid email, and a password (at least 4 characters).";
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return "ERROR: Please enter a valid email address.";
        }
        if (initialIncomeAndWallet < 0) {
            return "ERROR: Starting income/balance cannot be negative.";
        }

        try (Connection conn = getConnection()) {
            try (PreparedStatement check = conn.prepareStatement("SELECT 1 FROM users WHERE lower(email) = ?")) {
                check.setString(1, cleanEmail);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return "ERROR: An account with this email already exists. Please sign in instead.";
                    }
                }
            }

            String generatedId = generateNextUserId(conn);
            UserAccount newUser = new UserAccount(
                    generatedId,
                    cleanName,
                    cleanEmail,
                    UserAccount.hashPassword(cleanPass)
            );
            newUser.setPeriodIncome(initialIncomeAndWallet);
            newUser.setWalletBalance(initialIncomeAndWallet);

            String insertSql = "INSERT INTO users (pocket_plan_id, full_name, email, password_hash, wallet_balance, " +
                    "currency, time_frame, total_period_days, days_left, period_income, savings_goal, " +
                    "limit_food, limit_transport, limit_rent_bills, limit_data_airtime, limit_savings, limit_unidentified, limit_other) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, newUser.getPocketPlanId());
                ps.setString(2, newUser.getFullName());
                ps.setString(3, newUser.getEmail());
                ps.setString(4, newUser.getPasswordHash());
                ps.setDouble(5, newUser.getWalletBalance());
                ps.setString(6, newUser.getCurrency());
                ps.setString(7, newUser.getTimeFrame());
                ps.setInt(8, newUser.getTotalPeriodDays());
                ps.setInt(9, newUser.getDaysLeft());
                ps.setDouble(10, newUser.getPeriodIncome());
                ps.setDouble(11, newUser.getSavingsGoal());
                ps.setDouble(12, newUser.getCategoryLimit("Food"));
                ps.setDouble(13, newUser.getCategoryLimit("Transport"));
                ps.setDouble(14, newUser.getCategoryLimit("Rent/Bills"));
                ps.setDouble(15, newUser.getCategoryLimit("Data/Airtime"));
                ps.setDouble(16, newUser.getCategoryLimit("Savings"));
                ps.setDouble(17, newUser.getCategoryLimit("Unidentified"));
                ps.setDouble(18, newUser.getCategoryLimit("Other"));
                ps.executeUpdate();
            }

            this.activeUser = newUser;
            this.monthPlans.clear();
            this.currentExpenses.clear();
            this.currentTransactions.clear();

            ensureMonthPlanExists(getSelectedYearMonth(), initialIncomeAndWallet, newUser.getSavingsGoal(), newUser.copyCategoryLimits());

            if (initialIncomeAndWallet > 0) {
                recordTransaction("INCOME", "Initial Income", "Starting income & balance (" + getSelectedYearMonth() + ")", initialIncomeAndWallet);
            }
            return "SUCCESS:" + generatedId;
        } catch (SQLException e) {
            return "ERROR: Database error during sign up: " + e.getMessage();
        }
    }

    public String login(String identifier, String password) {
        String cleanIdOrEmail = (identifier == null) ? "" : identifier.trim();
        String cleanPass = (password == null) ? "" : password;

        if (cleanIdOrEmail.isEmpty() || cleanPass.isEmpty()) {
            return "ERROR: Please enter your PocketPlan ID or Email and your Password.";
        }

        String inputHash = UserAccount.hashPassword(cleanPass);
        String sql = "SELECT * FROM users WHERE upper(pocket_plan_id) = ? OR lower(email) = ? LIMIT 1";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cleanIdOrEmail.toUpperCase());
            ps.setString(2, cleanIdOrEmail.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "ERROR: No account found for that PocketPlan ID or Email.";
                }
                String storedHash = rs.getString("password_hash");
                if (!storedHash.equals(inputHash)) {
                    return "ERROR: Incorrect password.";
                }

                UserAccount acc = new UserAccount(
                        rs.getString("pocket_plan_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        storedHash
                );
                acc.setWalletBalance(rs.getDouble("wallet_balance"));
                acc.setCurrency(rs.getString("currency"));
                acc.setTimeFrame(rs.getString("time_frame"));
                acc.setTotalPeriodDays(rs.getInt("total_period_days"));
                acc.setDaysLeft(rs.getInt("days_left"));
                acc.setPeriodIncome(rs.getDouble("period_income"));
                acc.setSavingsGoal(rs.getDouble("savings_goal"));
                acc.setCategoryLimit("Food", rs.getDouble("limit_food"));
                acc.setCategoryLimit("Transport", rs.getDouble("limit_transport"));
                acc.setCategoryLimit("Rent/Bills", rs.getDouble("limit_rent_bills"));
                acc.setCategoryLimit("Data/Airtime", rs.getDouble("limit_data_airtime"));
                acc.setCategoryLimit("Savings", rs.getDouble("limit_savings"));
                acc.setCategoryLimit("Unidentified", rs.getDouble("limit_unidentified"));
                acc.setCategoryLimit("Other", rs.getDouble("limit_other"));

                this.activeUser = acc;
                loadMonthPlans();
                ensureMonthPlanExists(getSelectedYearMonth(), acc.getPeriodIncome(), acc.getSavingsGoal(), acc.copyCategoryLimits());
                loadCurrentUserExpenses();
                loadCurrentUserTransactions();
                return "SUCCESS:" + acc.getPocketPlanId();
            }
        } catch (SQLException e) {
            return "ERROR: Database error during login: " + e.getMessage();
        }
    }

    private void updateUserInDb() {
        if (activeUser == null) return;
        String sql = "UPDATE users SET wallet_balance = ?, currency = ?, time_frame = ?, total_period_days = ?, " +
                "days_left = ?, period_income = ?, savings_goal = ?, " +
                "limit_food = ?, limit_transport = ?, limit_rent_bills = ?, limit_data_airtime = ?, " +
                "limit_savings = ?, limit_unidentified = ?, limit_other = ? WHERE pocket_plan_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, activeUser.getWalletBalance());
            ps.setString(2, activeUser.getCurrency());
            ps.setString(3, activeUser.getTimeFrame());
            ps.setInt(4, activeUser.getTotalPeriodDays());
            ps.setInt(5, activeUser.getDaysLeft());
            ps.setDouble(6, activeUser.getPeriodIncome());
            ps.setDouble(7, activeUser.getSavingsGoal());
            ps.setDouble(8, activeUser.getCategoryLimit("Food"));
            ps.setDouble(9, activeUser.getCategoryLimit("Transport"));
            ps.setDouble(10, activeUser.getCategoryLimit("Rent/Bills"));
            ps.setDouble(11, activeUser.getCategoryLimit("Data/Airtime"));
            ps.setDouble(12, activeUser.getCategoryLimit("Savings"));
            ps.setDouble(13, activeUser.getCategoryLimit("Unidentified"));
            ps.setDouble(14, activeUser.getCategoryLimit("Other"));
            ps.setString(15, activeUser.getPocketPlanId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
        }
    }

    private void saveMonthPlanToDb(MonthPlan mp) {
        if (activeUser == null) return;
        String sql = "INSERT OR REPLACE INTO month_plans (pocket_plan_id, year_month, income, savings_goal, " +
                "limit_food, limit_transport, limit_rent_bills, limit_data_airtime, limit_savings, limit_unidentified, limit_other) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, activeUser.getPocketPlanId());
            ps.setString(2, mp.yearMonth);
            ps.setDouble(3, mp.income);
            ps.setDouble(4, mp.savingsGoal);
            ps.setDouble(5, mp.limits.getOrDefault("Food", 0.0));
            ps.setDouble(6, mp.limits.getOrDefault("Transport", 0.0));
            ps.setDouble(7, mp.limits.getOrDefault("Rent/Bills", 0.0));
            ps.setDouble(8, mp.limits.getOrDefault("Data/Airtime", 0.0));
            ps.setDouble(9, mp.limits.getOrDefault("Savings", 0.0));
            ps.setDouble(10, mp.limits.getOrDefault("Unidentified", 0.0));
            ps.setDouble(11, mp.limits.getOrDefault("Other", 0.0));
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving month plan: " + e.getMessage());
        }
    }

    private void recordTransaction(String type, String category, String description, double amount) {
        if (activeUser == null) return;
        String now = LocalDateTime.now().format(TS_FMT);
        String sql = "INSERT INTO transactions (pocket_plan_id, year_month, timestamp, tx_type, category, description, amount, balance_after) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, activeUser.getPocketPlanId());
            ps.setString(2, getSelectedYearMonth());
            ps.setString(3, now);
            ps.setString(4, type);
            ps.setString(5, category);
            ps.setString(6, description);
            ps.setDouble(7, amount);
            ps.setDouble(8, activeUser.getWalletBalance());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                int newId = rs.next() ? rs.getInt(1) : (currentTransactions.size() + 1);
                currentTransactions.add(new TransactionRecord(newId, now, type, category, description, amount, activeUser.getWalletBalance()));
            }
        } catch (SQLException e) {
            System.err.println("Error recording transaction: " + e.getMessage());
        }
    }

    public String getCurrency() { return activeUser != null ? activeUser.getCurrency() : "RWF"; }
    public String getTimeFrame() { return activeUser != null ? activeUser.getTimeFrame() : "Monthly"; }
    public double getWalletBalance() { return activeUser != null ? activeUser.getWalletBalance() : 0.0; }

    public double getTotalIncome() {
        MonthPlan mp = monthPlans.get(getSelectedYearMonth());
        if (mp != null) return mp.income;
        return activeUser != null ? activeUser.getPeriodIncome() : 0.0;
    }

    public int getDaysLeft() { return activeUser != null ? activeUser.getDaysLeft() : 30; }
    public int getTotalPeriodDays() { return activeUser != null ? activeUser.getTotalPeriodDays() : 30; }

    public double getSavingsGoal() {
        MonthPlan mp = monthPlans.get(getSelectedYearMonth());
        if (mp != null) return mp.savingsGoal;
        return activeUser != null ? activeUser.getSavingsGoal() : 0.0;
    }

    public double getCategoryLimit(String category) {
        MonthPlan mp = monthPlans.get(getSelectedYearMonth());
        if (mp != null && mp.limits.containsKey(category)) {
            return mp.limits.get(category);
        }
        return activeUser != null ? activeUser.getCategoryLimit(category) : 0.0;
    }

    public List<Expense> getExpenses() { return Collections.unmodifiableList(currentExpenses); }
    public List<TransactionRecord> getTransactions() { return Collections.unmodifiableList(currentTransactions); }

    public void addIncomeOrTopUp(double amount, String note) {
        if (activeUser == null || amount <= 0) return;
        String cleanNote = (note == null || note.trim().isEmpty()) ? "Income / Top-Up" : note.trim();
        String ym = getSelectedYearMonth();
        ensureMonthPlanExists(ym, activeUser.getPeriodIncome(), activeUser.getSavingsGoal(), activeUser.copyCategoryLimits());
        MonthPlan mp = monthPlans.get(ym);
        mp.income += amount;

        activeUser.setPeriodIncome(mp.income);
        activeUser.adjustWalletBalance(amount);
        updateUserInDb();
        saveMonthPlanToDb(mp);
        recordTransaction("INCOME", "Income/Top-Up", cleanNote + " (" + ym + ")", amount);
    }

    public void updateBudgetSettings(String currency, String timeFrame, double income,
                                     double walletBalance, int daysLeft, double savingsGoal,
                                     Map<String, Double> limits) {
        if (activeUser == null) return;
        double oldWallet = activeUser.getWalletBalance();
        String ym = getSelectedYearMonth();
        ensureMonthPlanExists(ym, income, savingsGoal, limits);
        MonthPlan mp = monthPlans.get(ym);
        mp.income = income;
        mp.savingsGoal = savingsGoal;
        mp.limits.putAll(limits);

        activeUser.setCurrency(currency);
        activeUser.setTimeFrame(timeFrame);
        activeUser.setPeriodIncome(income);
        activeUser.setWalletBalance(walletBalance);
        activeUser.setDaysLeft(daysLeft);
        activeUser.setSavingsGoal(savingsGoal);
        for (Map.Entry<String, Double> e : limits.entrySet()) {
            activeUser.setCategoryLimit(e.getKey(), e.getValue());
        }

        updateUserInDb();
        saveMonthPlanToDb(mp);

        double diff = walletBalance - oldWallet;
        if (Math.abs(diff) > 0.0001) {
            if (diff > 0) {
                recordTransaction("INCOME", "Balance Update", "Balance adjustment (" + ym + ")", diff);
            } else {
                recordTransaction("EXPENSE", "Unidentified", "Balance adjustment (" + ym + ")", Math.abs(diff));
            }
        }
    }

    public void addExpense(String category, String description, double amount, String date) {
        if (activeUser == null) return;
        String cleanCat = (category == null || category.trim().isEmpty()) ? "Unidentified" : category.trim();
        String cleanDesc = (description == null || description.trim().isEmpty())
                ? ("Unidentified".equalsIgnoreCase(cleanCat) ? "Unidentified expense" : cleanCat + " expense")
                : description.trim();
        String cleanDate = (date == null || date.trim().isEmpty()) ? LocalDate.now().toString() : date.trim();

        String sql = "INSERT INTO expenses (pocket_plan_id, year_month, category, description, amount, expense_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, activeUser.getPocketPlanId());
            ps.setString(2, getSelectedYearMonth());
            ps.setString(3, cleanCat);
            ps.setString(4, cleanDesc);
            ps.setDouble(5, amount);
            ps.setString(6, cleanDate);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                int newId = rs.next() ? rs.getInt(1) : (currentExpenses.size() + 1);
                currentExpenses.add(new Expense(newId, cleanCat, cleanDesc, amount, cleanDate));
            }
            activeUser.adjustWalletBalance(-amount);
            updateUserInDb();
            recordTransaction("EXPENSE", cleanCat, cleanDesc + " (" + getSelectedYearMonth() + ")", amount);
        } catch (SQLException e) {
            System.err.println("Error adding expense: " + e.getMessage());
        }
    }

    public boolean deleteExpenseById(int id) {
        if (activeUser == null) return false;
        Iterator<Expense> it = currentExpenses.iterator();
        while (it.hasNext()) {
            Expense e = it.next();
            if (e.getId() == id) {
                try (Connection conn = getConnection();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM expenses WHERE id = ? AND pocket_plan_id = ?")) {
                    ps.setInt(1, id);
                    ps.setString(2, activeUser.getPocketPlanId());
                    ps.executeUpdate();
                } catch (SQLException ex) {
                    System.err.println("Error deleting expense: " + ex.getMessage());
                    return false;
                }
                it.remove();
                activeUser.adjustWalletBalance(e.getAmount());
                updateUserInDb();
                recordTransaction("INCOME", "Expense Refund", "Deleted expense #" + e.getId() + " (" + getSelectedYearMonth() + ")", e.getAmount());
                return true;
            }
        }
        return false;
    }

    public void clearAllExpenses() {
        if (activeUser == null) return;
        double refunded = getTotalSpent();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM expenses WHERE pocket_plan_id = ? AND year_month = ?")) {
            ps.setString(1, activeUser.getPocketPlanId());
            ps.setString(2, getSelectedYearMonth());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error clearing expenses: " + e.getMessage());
            return;
        }
        currentExpenses.clear();
        if (refunded > 0) {
            activeUser.adjustWalletBalance(refunded);
            updateUserInDb();
            recordTransaction("INCOME", "Expense Refund", "Cleared expenses (" + getSelectedYearMonth() + ")", refunded);
        }
    }

    public double getTotalAllocated() {
        double sum = 0;
        for (String cat : CATEGORIES) sum += getCategoryLimit(cat);
        return sum;
    }

    public double getTotalSpent() {
        double sum = 0;
        for (Expense e : currentExpenses) sum += e.getAmount();
        return sum;
    }

    public double getSpentInCategory(String category) {
        double sum = 0;
        for (Expense e : currentExpenses) {
            if (e.getCategory().equalsIgnoreCase(category)) sum += e.getAmount();
        }
        return sum;
    }

    public double getRemainingFromIncome() { return getTotalIncome() - getTotalSpent(); }

    public double getDailySafeToSpend() {
        double available = Math.min(getWalletBalance(), getRemainingFromIncome());
        if (available <= 0) return 0.0;
        return available / getDaysLeft();
    }

    public String getTopSpendingCategory() {
        String topCat = "None";
        double maxSpent = 0;
        for (String cat : CATEGORIES) {
            double spent = getSpentInCategory(cat);
            if (spent > maxSpent) {
                maxSpent = spent;
                topCat = cat;
            }
        }
        return topCat;
    }

    public List<String> getThresholdAlerts() {
        List<String> alerts = new ArrayList<>();
        if (activeUser == null) return alerts;

        String cur = getCurrency();
        double income = getTotalIncome();
        double spent = getTotalSpent();

        if (getWalletBalance() < 0) {
            alerts.add(String.format("Balance is below zero (%,.2f %s).", getWalletBalance(), cur));
        }

        if (income > 0) {
            double ratio = spent / income;
            if (ratio >= 1.0) {
                alerts.add(String.format("Budget exceeded for %s (%.0f%% used).", getSelectedYearMonth(), ratio * 100));
            } else if (ratio >= 0.8) {
                alerts.add(String.format("%.0f%% of %s income used.", ratio * 100, getSelectedYearMonth()));
            }
        }

        for (String cat : CATEGORIES) {
            double limit = getCategoryLimit(cat);
            double catSpent = getSpentInCategory(cat);
            if (limit > 0) {
                double ratio = catSpent / limit;
                if (ratio >= 1.0) {
                    alerts.add(String.format("%s overspent (%.0f%%).", cat, ratio * 100));
                } else if (ratio >= 0.8) {
                    alerts.add(String.format("%s near limit (%.0f%%).", cat, ratio * 100));
                }
            }
        }

        if (alerts.isEmpty()) alerts.add("All categories within safe limits.");
        return alerts;
    }

    public String getSavingsEstimateSummary() {
        if (activeUser == null) return "";
        double goal = getSavingsGoal();
        String cur = getCurrency();
        if (goal <= 0) return "Set a savings goal above 0 to estimate timeline.";

        double surplus = getRemainingFromIncome();
        double dedicatedSavings = getSpentInCategory("Savings");
        double rate = Math.max(surplus, dedicatedSavings);
        if (rate <= 0) return String.format("Goal: %,.2f %s — No surplus yet.", goal, cur);

        double periods = Math.ceil(goal / rate);
        double months = (periods * getTotalPeriodDays()) / 30.0;
        return String.format("Goal: %,.2f %s (~%.0f period(s) / %.1f mo).", goal, cur, periods, months);
    }

    public List<MonthlyStatusRow> getAllMonthlyStatuses() {
        List<MonthlyStatusRow> list = new ArrayList<>();
        if (activeUser == null) return list;

        List<String> sortedKeys = new ArrayList<>(monthPlans.keySet());
        Collections.sort(sortedKeys);

        for (String ym : sortedKeys) {
            MonthPlan mp = monthPlans.get(ym);
            double spent = queryExpensesTotalForMonth(activeUser.getPocketPlanId(), ym);
            double rem = mp.income - spent;
            String st;
            if (mp.income <= 0 && spent <= 0) st = "Not Started";
            else if (spent > mp.income) st = "Over Budget";
            else if (mp.income > 0 && (spent / mp.income) >= 0.8) st = "Near Limit";
            else st = "On Track";
            list.add(new MonthlyStatusRow(ym, mp.income, spent, rem, st));
        }
        return list;
    }

    private double queryExpensesTotalForMonth(String pocketPlanId, String ym) {
        if (ym.equals(getSelectedYearMonth())) return getTotalSpent();
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE pocket_plan_id = ? AND year_month = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pocketPlanId);
            ps.setString(2, ym);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        } catch (SQLException e) {
            return 0.0;
        }
    }

    private void loadMonthPlans() {
        monthPlans.clear();
        if (activeUser == null) return;
        String sql = "SELECT * FROM month_plans WHERE pocket_plan_id = ? ORDER BY year_month ASC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, activeUser.getPocketPlanId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ym = rs.getString("year_month");
                    double inc = rs.getDouble("income");
                    double goal = rs.getDouble("savings_goal");
                    MonthPlan mp = new MonthPlan(ym, inc, goal);
                    mp.limits.put("Food", rs.getDouble("limit_food"));
                    mp.limits.put("Transport", rs.getDouble("limit_transport"));
                    mp.limits.put("Rent/Bills", rs.getDouble("limit_rent_bills"));
                    mp.limits.put("Data/Airtime", rs.getDouble("limit_data_airtime"));
                    mp.limits.put("Savings", rs.getDouble("limit_savings"));
                    mp.limits.put("Unidentified", rs.getDouble("limit_unidentified"));
                    mp.limits.put("Other", rs.getDouble("limit_other"));
                    monthPlans.put(ym, mp);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading month plans: " + e.getMessage());
        }
    }

    private void loadCurrentUserExpenses() {
        currentExpenses.clear();
        if (activeUser == null) return;
        String sql = "SELECT id, category, description, amount, expense_date FROM expenses WHERE pocket_plan_id = ? AND year_month = ? ORDER BY id ASC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, activeUser.getPocketPlanId());
            ps.setString(2, getSelectedYearMonth());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    currentExpenses.add(new Expense(
                            rs.getInt("id"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getDouble("amount"),
                            rs.getString("expense_date")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading expenses: " + e.getMessage());
        }
    }

    private void loadCurrentUserTransactions() {
        currentTransactions.clear();
        if (activeUser == null) return;
        String sql = "SELECT id, timestamp, tx_type, category, description, amount, balance_after FROM transactions WHERE pocket_plan_id = ? AND year_month = ? ORDER BY id ASC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, activeUser.getPocketPlanId());
            ps.setString(2, getSelectedYearMonth());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    currentTransactions.add(new TransactionRecord(
                            rs.getInt("id"),
                            rs.getString("timestamp"),
                            rs.getString("tx_type"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getDouble("amount"),
                            rs.getDouble("balance_after")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading transactions: " + e.getMessage());
        }
    }
}
