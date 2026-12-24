package model;

import java.io.*;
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
    private final File dataDir;
    private final File usersFile;

    private final Map<String, UserAccount> usersById = new LinkedHashMap<>();
    private final Map<String, MonthPlan> monthPlans = new LinkedHashMap<>();
    private final List<Expense> currentExpenses = new ArrayList<>();
    private final List<TransactionRecord> currentTransactions = new ArrayList<>();

    private UserAccount activeUser;
    private int selectedYear;
    private int selectedMonth;

    private int nextExpenseId = 1;
    private int nextTransactionId = 1;
    private int nextUserNumber = 1001;

    public BudgetModel() {
        this.dataDir = new File(System.getProperty("user.home"), "PocketPlanData");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        this.usersFile = new File(dataDir, "pocketplan_users.csv");

        LocalDate now = LocalDate.now();
        this.selectedYear = now.getYear();
        this.selectedMonth = now.getMonthValue();
        loadUsers();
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
        if (activeUser != null) {
            saveCurrentUserExpenses();
            saveCurrentUserTransactions();
            saveMonthPlans();
        }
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
        saveCurrentUserExpenses();
        saveCurrentUserTransactions();
        saveMonthPlans();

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

        if (!monthPlans.containsKey(newYm)) {
            MonthPlan fresh = new MonthPlan(newYm, carryIncome, carryGoal);
            fresh.limits.putAll(carryLimits);
            monthPlans.put(newYm, fresh);
            saveMonthPlans();
        }

        loadCurrentUserExpenses();
        loadCurrentUserTransactions();
    }

    private void ensureMonthPlanExists(String ym, double defaultIncome, double defaultGoal, Map<String, Double> defaultLimits) {
        if (!monthPlans.containsKey(ym)) {
            MonthPlan mp = new MonthPlan(ym, defaultIncome, defaultGoal);
            mp.limits.putAll(defaultLimits);
            monthPlans.put(ym, mp);
        }
    }

    public UserAccount getActiveUser() { return activeUser; }
    public boolean isLoggedIn() { return activeUser != null; }

    public void logout() {
        if (activeUser != null) {
            saveUsers();
            saveMonthPlans();
            saveCurrentUserExpenses();
            saveCurrentUserTransactions();
        }
        activeUser = null;
        monthPlans.clear();
        currentExpenses.clear();
        currentTransactions.clear();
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
        for (UserAccount u : usersById.values()) {
            if (u.getEmail().equalsIgnoreCase(cleanEmail)) {
                return "ERROR: An account with this email already exists. Please sign in instead.";
            }
        }

        String generatedId;
        do {
            generatedId = "PP-" + (nextUserNumber++);
        } while (usersById.containsKey(generatedId));

        UserAccount newUser = new UserAccount(
                generatedId,
                cleanName,
                cleanEmail,
                UserAccount.hashPassword(cleanPass)
        );
        newUser.setPeriodIncome(initialIncomeAndWallet);
        newUser.setWalletBalance(initialIncomeAndWallet);

        usersById.put(generatedId, newUser);
        this.activeUser = newUser;
        this.monthPlans.clear();
        this.currentExpenses.clear();
        this.currentTransactions.clear();
        this.nextExpenseId = 1;
        this.nextTransactionId = 1;

        ensureMonthPlanExists(getSelectedYearMonth(), initialIncomeAndWallet, newUser.getSavingsGoal(), newUser.copyCategoryLimits());

        if (initialIncomeAndWallet > 0) {
            recordTransaction("INCOME", "Initial Income", "Starting income & balance (" + getSelectedYearMonth() + ")", initialIncomeAndWallet);
        }

        saveUsers();
        saveMonthPlans();
        saveCurrentUserExpenses();
        saveCurrentUserTransactions();
        return "SUCCESS:" + generatedId;
    }

    public String login(String identifier, String password) {
        String cleanIdOrEmail = (identifier == null) ? "" : identifier.trim();
        String cleanPass = (password == null) ? "" : password;

        if (cleanIdOrEmail.isEmpty() || cleanPass.isEmpty()) {
            return "ERROR: Please enter your PocketPlan ID or Email and your Password.";
        }

        String inputHash = UserAccount.hashPassword(cleanPass);
        UserAccount matched = null;

        UserAccount byId = usersById.get(cleanIdOrEmail.toUpperCase());
        if (byId != null) {
            matched = byId;
        } else {
            for (UserAccount u : usersById.values()) {
                if (u.getEmail().equalsIgnoreCase(cleanIdOrEmail)) {
                    matched = u;
                    break;
                }
            }
        }

        if (matched == null) {
            return "ERROR: No account found for that PocketPlan ID or Email.";
        }
        if (!matched.getPasswordHash().equals(inputHash)) {
            return "ERROR: Incorrect password.";
        }

        this.activeUser = matched;
        loadMonthPlans();
        ensureMonthPlanExists(getSelectedYearMonth(), matched.getPeriodIncome(), matched.getSavingsGoal(), matched.copyCategoryLimits());
        loadCurrentUserExpenses();
        loadCurrentUserTransactions();
        return "SUCCESS:" + matched.getPocketPlanId();
    }

    private void recordTransaction(String type, String category, String description, double amount) {
        if (activeUser == null) return;
        String now = LocalDateTime.now().format(TS_FMT);
        currentTransactions.add(new TransactionRecord(
                nextTransactionId++,
                now,
                type,
                category,
                description,
                amount,
                activeUser.getWalletBalance()
        ));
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
        recordTransaction("INCOME", "Income/Top-Up", cleanNote + " (" + ym + ")", amount);

        saveUsers();
        saveMonthPlans();
        saveCurrentUserTransactions();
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

        double diff = walletBalance - oldWallet;
        if (Math.abs(diff) > 0.0001) {
            if (diff > 0) {
                recordTransaction("INCOME", "Balance Update", "Balance adjustment (" + ym + ")", diff);
            } else {
                recordTransaction("EXPENSE", "Unidentified", "Balance adjustment (" + ym + ")", Math.abs(diff));
            }
        }

        saveUsers();
        saveMonthPlans();
        saveCurrentUserTransactions();
    }

    public void addExpense(String category, String description, double amount, String date) {
        if (activeUser == null) return;
        String cleanCat = (category == null || category.trim().isEmpty()) ? "Unidentified" : category.trim();
        String cleanDesc = (description == null || description.trim().isEmpty())
                ? ("Unidentified".equalsIgnoreCase(cleanCat) ? "Unidentified expense" : cleanCat + " expense")
                : description.trim();

        Expense exp = new Expense(nextExpenseId++, cleanCat, cleanDesc, amount, date);
        currentExpenses.add(exp);
        activeUser.adjustWalletBalance(-amount);
        recordTransaction("EXPENSE", cleanCat, cleanDesc + " (" + getSelectedYearMonth() + ")", amount);

        saveUsers();
        saveCurrentUserExpenses();
        saveCurrentUserTransactions();
    }

    public boolean deleteExpenseById(int id) {
        if (activeUser == null) return false;
        Iterator<Expense> it = currentExpenses.iterator();
        while (it.hasNext()) {
            Expense e = it.next();
            if (e.getId() == id) {
                it.remove();
                activeUser.adjustWalletBalance(e.getAmount());
                recordTransaction("INCOME", "Expense Refund", "Deleted expense #" + e.getId() + " (" + getSelectedYearMonth() + ")", e.getAmount());
                saveUsers();
                saveCurrentUserExpenses();
                saveCurrentUserTransactions();
                return true;
            }
        }
        return false;
    }

    public void clearAllExpenses() {
        if (activeUser == null) return;
        double refunded = getTotalSpent();
        currentExpenses.clear();
        nextExpenseId = 1;
        if (refunded > 0) {
            activeUser.adjustWalletBalance(refunded);
            recordTransaction("INCOME", "Expense Refund", "Cleared expenses (" + getSelectedYearMonth() + ")", refunded);
        }
        saveUsers();
        saveCurrentUserExpenses();
        saveCurrentUserTransactions();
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
            double spent = readExpensesTotalForMonth(activeUser.getPocketPlanId(), ym);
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

    private double readExpensesTotalForMonth(String pocketPlanId, String ym) {
        if (ym.equals(getSelectedYearMonth())) return getTotalSpent();
        File f = getMonthExpenseFile(pocketPlanId, ym);
        if (!f.exists()) return 0.0;
        double total = 0.0;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                Expense e = Expense.fromCsvRow(line);
                if (e != null) total += e.getAmount();
            }
        } catch (IOException ignored) {
        }
        return total;
    }

    private File getMonthPlansFile(String pocketPlanId) {
        return new File(dataDir, "pocketplan_months_" + pocketPlanId + ".csv");
    }

    private File getMonthExpenseFile(String pocketPlanId, String ym) {
        return new File(dataDir, "pocketplan_expenses_" + pocketPlanId + "_" + ym + ".csv");
    }

    private File getMonthTransactionFile(String pocketPlanId, String ym) {
        return new File(dataDir, "pocketplan_transactions_" + pocketPlanId + "_" + ym + ".csv");
    }

    public void saveUsers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(usersFile))) {
            pw.println("pocketPlanId,fullName,email,passwordHash,walletBalance,currency,timeFrame,totalPeriodDays,daysLeft,periodIncome,savingsGoal,limit_Food,limit_Transport,limit_Rent/Bills,limit_Data/Airtime,limit_Savings,limit_Unidentified,limit_Other");
            for (UserAccount u : usersById.values()) pw.println(u.toCsvRow());
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public void loadUsers() {
        if (!usersFile.exists()) return;
        usersById.clear();
        int maxNum = 1000;
        try (BufferedReader br = new BufferedReader(new FileReader(usersFile))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                UserAccount acc = UserAccount.fromCsvRow(line);
                if (acc != null) {
                    usersById.put(acc.getPocketPlanId(), acc);
                    if (acc.getPocketPlanId().startsWith("PP-")) {
                        try {
                            int num = Integer.parseInt(acc.getPocketPlanId().substring(3));
                            if (num > maxNum) maxNum = num;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
            nextUserNumber = maxNum + 1;
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    public void saveMonthPlans() {
        if (activeUser == null) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(getMonthPlansFile(activeUser.getPocketPlanId())))) {
            pw.println("yearMonth,income,savingsGoal,limit_Food,limit_Transport,limit_Rent/Bills,limit_Data/Airtime,limit_Savings,limit_Unidentified,limit_Other");
            for (MonthPlan mp : monthPlans.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(mp.yearMonth).append(",").append(mp.income).append(",").append(mp.savingsGoal);
                for (String cat : CATEGORIES) sb.append(",").append(mp.limits.getOrDefault(cat, 0.0));
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Error saving month plans: " + e.getMessage());
        }
    }

    public void loadMonthPlans() {
        monthPlans.clear();
        if (activeUser == null) return;
        File file = getMonthPlansFile(activeUser.getPocketPlanId());
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length >= 3) {
                    String ym = p[0].trim();
                    double inc = Double.parseDouble(p[1].trim());
                    double goal = Double.parseDouble(p[2].trim());
                    MonthPlan mp = new MonthPlan(ym, inc, goal);
                    for (int i = 0; i < CATEGORIES.length; i++) {
                        int idx = 3 + i;
                        if (idx < p.length) mp.limits.put(CATEGORIES[i], Double.parseDouble(p[idx].trim()));
                    }
                    monthPlans.put(ym, mp);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading month plans: " + e.getMessage());
        }
    }

    public void saveCurrentUserExpenses() {
        if (activeUser == null) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(getMonthExpenseFile(activeUser.getPocketPlanId(), getSelectedYearMonth())))) {
            pw.println("id,category,description,amount,date");
            for (Expense exp : currentExpenses) pw.println(exp.toCsvRow());
        } catch (IOException e) {
            System.err.println("Error saving expenses: " + e.getMessage());
        }
    }

    public void loadCurrentUserExpenses() {
        currentExpenses.clear();
        nextExpenseId = 1;
        if (activeUser == null) return;
        File file = getMonthExpenseFile(activeUser.getPocketPlanId(), getSelectedYearMonth());
        if (!file.exists()) return;

        int maxId = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                Expense exp = Expense.fromCsvRow(line);
                if (exp != null) {
                    currentExpenses.add(exp);
                    if (exp.getId() > maxId) maxId = exp.getId();
                }
            }
            nextExpenseId = maxId + 1;
        } catch (IOException e) {
            System.err.println("Error loading expenses: " + e.getMessage());
        }
    }

    public void saveCurrentUserTransactions() {
        if (activeUser == null) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(getMonthTransactionFile(activeUser.getPocketPlanId(), getSelectedYearMonth())))) {
            pw.println("id,timestamp,type,category,description,amount,balanceAfter");
            for (TransactionRecord tr : currentTransactions) pw.println(tr.toCsvRow());
        } catch (IOException e) {
            System.err.println("Error saving transactions: " + e.getMessage());
        }
    }

    public void loadCurrentUserTransactions() {
        currentTransactions.clear();
        nextTransactionId = 1;
        if (activeUser == null) return;
        File file = getMonthTransactionFile(activeUser.getPocketPlanId(), getSelectedYearMonth());
        if (!file.exists()) return;

        int maxId = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                TransactionRecord tr = TransactionRecord.fromCsvRow(line);
                if (tr != null) {
                    currentTransactions.add(tr);
                    if (tr.getId() > maxId) maxId = tr.getId();
                }
            }
            nextTransactionId = maxId + 1;
        } catch (IOException e) {
            System.err.println("Error loading transactions: " + e.getMessage());
        }
    }
}
