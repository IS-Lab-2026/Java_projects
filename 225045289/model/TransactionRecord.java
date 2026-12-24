package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransactionRecord {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private final String timestamp;
    private final String type;
    private final String category;
    private final String description;
    private final double amount;
    private final double balanceAfter;

    public TransactionRecord(int id, String timestamp, String type, String category,
                             String description, double amount, double balanceAfter) {
        this.id = id;
        this.timestamp = (timestamp == null || timestamp.trim().isEmpty())
                ? LocalDateTime.now().format(FMT)
                : timestamp.trim();
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public int getId() { return id; }
    public String getTimestamp() { return timestamp; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
}
