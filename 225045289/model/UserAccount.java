package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;

public class UserAccount {
    private final String pocketPlanId;
    private String fullName;
    private String email;
    private String passwordHash;

    private double walletBalance;
    private String currency;
    private String timeFrame;
    private int totalPeriodDays;
    private int daysLeft;
    private double periodIncome;
    private double savingsGoal;
    private final Map<String, Double> categoryLimits = new LinkedHashMap<>();

    public UserAccount(String pocketPlanId, String fullName, String email, String passwordHash) {
        this.pocketPlanId = pocketPlanId;
        this.fullName = fullName;
        this.email = email.toLowerCase().trim();
        this.passwordHash = passwordHash;

        this.walletBalance = 150000.0;
        this.currency = "RWF";
        this.timeFrame = "Monthly";
        this.totalPeriodDays = 30;
        this.daysLeft = 30;
        this.periodIncome = 150000.0;
        this.savingsGoal = 300000.0;
        setDefaultLimits();
    }

    public final void setDefaultLimits() {
        categoryLimits.put("Food", 45000.0);
        categoryLimits.put("Transport", 25000.0);
        categoryLimits.put("Rent/Bills", 40000.0);
        categoryLimits.put("Data/Airtime", 10000.0);
        categoryLimits.put("Savings", 20000.0);
        categoryLimits.put("Unidentified", 10000.0);
        categoryLimits.put("Other", 10000.0);
    }

    public static String hashPassword(String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(plainPassword.hashCode());
        }
    }

    public String getPocketPlanId() { return pocketPlanId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }

    public double getWalletBalance() { return walletBalance; }
    public void setWalletBalance(double walletBalance) { this.walletBalance = walletBalance; }
    public void adjustWalletBalance(double delta) { this.walletBalance += delta; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getTimeFrame() { return timeFrame; }
    public void setTimeFrame(String timeFrame) {
        this.timeFrame = timeFrame;
        this.totalPeriodDays = BudgetModel.getDefaultDaysForTimeFrame(timeFrame);
    }

    public int getTotalPeriodDays() { return totalPeriodDays; }
    public void setTotalPeriodDays(int totalPeriodDays) { this.totalPeriodDays = Math.max(1, totalPeriodDays); }

    public int getDaysLeft() { return Math.max(1, daysLeft); }
    public void setDaysLeft(int daysLeft) { this.daysLeft = Math.max(1, daysLeft); }

    public double getPeriodIncome() { return periodIncome; }
    public void setPeriodIncome(double periodIncome) { this.periodIncome = Math.max(0, periodIncome); }

    public double getSavingsGoal() { return savingsGoal; }
    public void setSavingsGoal(double savingsGoal) { this.savingsGoal = Math.max(0, savingsGoal); }

    public double getCategoryLimit(String category) {
        return categoryLimits.getOrDefault(category, 0.0);
    }

    public void setCategoryLimit(String category, double limit) {
        categoryLimits.put(category, Math.max(0, limit));
    }

    public Map<String, Double> copyCategoryLimits() {
        return new LinkedHashMap<>(categoryLimits);
    }

    public String toCsvRow() {
        StringBuilder sb = new StringBuilder();
        sb.append(pocketPlanId).append(",")
          .append(fullName.replace(",", " ").trim()).append(",")
          .append(email.replace(",", "").trim()).append(",")
          .append(passwordHash).append(",")
          .append(walletBalance).append(",")
          .append(currency).append(",")
          .append(timeFrame).append(",")
          .append(totalPeriodDays).append(",")
          .append(daysLeft).append(",")
          .append(periodIncome).append(",")
          .append(savingsGoal);

        for (String cat : BudgetModel.CATEGORIES) {
            sb.append(",").append(getCategoryLimit(cat));
        }
        return sb.toString();
    }

    public static UserAccount fromCsvRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split(",");
        if (parts.length < 11) return null;
        try {
            String id = parts[0].trim();
            String name = parts[1].trim();
            String email = parts[2].trim();
            String hash = parts[3].trim();
            UserAccount acc = new UserAccount(id, name, email, hash);
            acc.setWalletBalance(Double.parseDouble(parts[4].trim()));
            acc.setCurrency(parts[5].trim());
            acc.setTimeFrame(parts[6].trim());
            acc.setTotalPeriodDays(Integer.parseInt(parts[7].trim()));
            acc.setDaysLeft(Integer.parseInt(parts[8].trim()));
            acc.setPeriodIncome(Double.parseDouble(parts[9].trim()));
            acc.setSavingsGoal(Double.parseDouble(parts[10].trim()));

            for (int i = 0; i < BudgetModel.CATEGORIES.length; i++) {
                int idx = 11 + i;
                if (idx < parts.length) {
                    acc.setCategoryLimit(BudgetModel.CATEGORIES[i], Double.parseDouble(parts[idx].trim()));
                }
            }
            return acc;
        } catch (Exception e) {
            return null;
        }
    }
}
