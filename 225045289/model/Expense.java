package model;

import java.time.LocalDate;

public class Expense {
    private final int id;
    private final String category;
    private final String description;
    private final double amount;
    private final String date;

    public Expense(int id, String category, String description, double amount, String date) {
        this.id = id;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.date = (date == null || date.trim().isEmpty()) ? LocalDate.now().toString() : date.trim();
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }

    public String toCsvRow() {
        String safeDesc = description.replace(",", ";").replace("\n", " ").trim();
        String safeDate = date.replace(",", "").trim();
        return id + "," + category + "," + safeDesc + "," + amount + "," + safeDate;
    }

    public static Expense fromCsvRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split(",", 5);
        if (parts.length < 5) return null;
        try {
            int id = Integer.parseInt(parts[0].trim());
            String category = parts[1].trim();
            String description = parts[2].trim();
            double amount = Double.parseDouble(parts[3].trim());
            String date = parts[4].trim();
            return new Expense(id, category, description, amount, date);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
