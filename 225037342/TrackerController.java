package personalexpensetracker.controller;

import personalexpensetracker.model.*;
import personalexpensetracker.view.DashboardView;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class TrackerController {
    private final DataStore model;
    private final DashboardView view;
    private final String username;

    public TrackerController(DataStore model, DashboardView view, String username) {
        this.model = model; this.view = view; this.username = username;
    }
    public List<Category> categories() { return model.getCategories(username); }
    public List<Transaction> transactions() { return model.getTransactions(username); }
    public List<Budget> budgets() { return model.getBudgets(username); }

    public void addCategory(String name) {
        model.addCategory(username, name); view.refresh();
    }
    public void deleteCategory(String name) {
        model.deleteCategory(username, name); view.refresh();
    }
    public void addTransaction(String type, String category, String amount,
                               String date, String description) {
        if (category == null) throw new IllegalArgumentException("Create a category first.");
        double value = Double.parseDouble(amount.trim());
        if (value <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        LocalDate parsedDate = LocalDate.parse(date.trim());
        model.addTransaction(username, new Transaction(type, category, value, parsedDate, description.trim()));
        view.refresh();
    }
    public void deleteTransaction(int index) {
        model.deleteTransaction(username, index); view.refresh();
    }
    public void saveBudget(String category, String month, String limit) {
        if (category == null) throw new IllegalArgumentException("Create a category first.");
        double value = Double.parseDouble(limit.trim());
        if (value <= 0) throw new IllegalArgumentException("Budget must be greater than zero.");
        YearMonth.parse(month.trim());
        model.saveBudget(username, new Budget(category, month.trim(), value));
        view.refresh();
    }
    public String report() {
        double income = 0, expenses = 0;
        for (Transaction t : transactions()) {
            if ("INCOME".equals(t.getType())) income += t.getAmount();
            else expenses += t.getAmount();
        }
        return String.format("<html><center>Total income: %,.2f RWF<br>"
                + "Total expenses: %,.2f RWF<br>Balance: %,.2f RWF</center></html>",
                income, expenses, income - expenses);
    }
}

