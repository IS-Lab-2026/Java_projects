package personalexpensetracker.model;
import java.io.Serializable;
import java.time.LocalDate;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String type, category, description;
    private final double amount;
    private final LocalDate date;
    public Transaction(String type, String category, double amount, LocalDate date, String description) {
        this.type = type; this.category = category; this.amount = amount;
        this.date = date; this.description = description;
    }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
}
