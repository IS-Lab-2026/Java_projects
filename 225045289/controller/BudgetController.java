package controller;

import model.BudgetModel;
import view.BudgetView;

import javax.swing.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class BudgetController {
    private final BudgetModel model;
    private final BudgetView view;

    public BudgetController(BudgetModel model, BudgetView view) {
        this.model = model;
        this.view = view;
        bindEvents();
    }

    private void bindEvents() {
        view.onLogin(e -> handleLogin());
        view.onSignUp(e -> handleSignUp());
        view.onLogout(e -> handleLogout());
        view.onAddIncome(e -> handleAddIncome());
        view.onStartNextMonth(e -> handleStartNextMonth());
        view.onPeriodChanged(e -> handlePeriodChange());

        view.onNavigate(BudgetView.PAGE_HOME, e -> navigateTo(BudgetView.PAGE_HOME));
        view.onNavigate(BudgetView.PAGE_MONTHLY_STATUS, e -> navigateTo(BudgetView.PAGE_MONTHLY_STATUS));
        view.onNavigate(BudgetView.PAGE_BUDGET, e -> navigateTo(BudgetView.PAGE_BUDGET));
        view.onNavigate(BudgetView.PAGE_EXPENSE, e -> navigateTo(BudgetView.PAGE_EXPENSE));
        view.onNavigate(BudgetView.PAGE_EXPENSES_LIST, e -> navigateTo(BudgetView.PAGE_EXPENSES_LIST));
        view.onNavigate(BudgetView.PAGE_TRANSACTIONS, e -> navigateTo(BudgetView.PAGE_TRANSACTIONS));

        view.onSaveBudget(e -> handleSaveBudget());
        view.onAddExpense(e -> handleAddExpense());
        view.onQuickUnidentified(e -> handleQuickUnidentified());
        view.onDeleteExpense(e -> handleDeleteExpense());
        view.onClearExpenses(e -> handleClearExpenses());
        view.onFilterExpenses(e -> refreshView());
    }

    private void navigateTo(String page) {
        if (!model.isLoggedIn()) return;
        syncFormFromModel();
        refreshView();
        view.openPage(page);
    }

    private void handleLogin() {
        String result = model.login(view.getLoginIdentifier(), view.getLoginPassword());
        if (result.startsWith("SUCCESS:")) {
            view.clearLoginFields();
            syncFormFromModel();
            refreshView();
            view.showAppScreen(BudgetView.PAGE_HOME);
        } else {
            JOptionPane.showMessageDialog(view, result.replace("ERROR: ", ""),
                    "Sign In Failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleSignUp() {
        double initialAmt;
        try {
            initialAmt = Double.parseDouble(view.getRegInitialAmountText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter a valid starting income/balance.",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String result = model.signUp(
                view.getRegName(),
                view.getRegEmail(),
                view.getRegPassword(),
                initialAmt
        );

        if (result.startsWith("SUCCESS:")) {
            String newId = result.substring("SUCCESS:".length());
            view.clearRegPassword();
            JOptionPane.showMessageDialog(
                    view,
                    "Account created.\nYour PocketPlan ID is: " + newId +
                            "\nSign in next time with " + newId + " or " + view.getRegEmail() + " and your password.",
                    "PocketPlan ID Assigned",
                    JOptionPane.INFORMATION_MESSAGE
            );
            syncFormFromModel();
            refreshView();
            view.showAppScreen(BudgetView.PAGE_HOME);
        } else {
            JOptionPane.showMessageDialog(view, result.replace("ERROR: ", ""),
                    "Sign Up Failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleLogout() {
        model.logout();
        view.clearLoginFields();
        view.showAuthScreen();
    }

    private void handlePeriodChange() {
        if (view.isUpdatingPeriodCombos() || !model.isLoggedIn()) return;
        Integer yr = view.getSelectedYearInput();
        int m = view.getSelectedMonthInput();
        if (yr != null && m >= 1) {
            model.selectYearMonth(yr, m);
            syncFormFromModel();
            refreshView();
        }
    }

    private void handleStartNextMonth() {
        if (!model.isLoggedIn()) return;
        String currentYm = model.getSelectedYearMonth();
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Finish " + currentYm + " and start the next month with its own isolated budget & history?",
                "Start Next Month",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            model.startNextMonth();
            syncFormFromModel();
            refreshView();
            JOptionPane.showMessageDialog(view, "Now viewing month: " + model.getSelectedYearMonth());
        }
    }

    private void handleAddIncome() {
        String amtStr = JOptionPane.showInputDialog(view,
                "Enter income to add for " + model.getSelectedYearMonth() + " (" + model.getCurrency() + "):",
                "Add Income", JOptionPane.PLAIN_MESSAGE);
        if (amtStr == null || amtStr.trim().isEmpty()) return;

        try {
            double amt = Double.parseDouble(amtStr.trim());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(view, "Amount must be greater than zero.");
                return;
            }
            String note = JOptionPane.showInputDialog(view,
                    "Description / source (optional):",
                    "Income Note", JOptionPane.PLAIN_MESSAGE);
            model.addIncomeOrTopUp(amt, note);
            syncFormFromModel();
            refreshView();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter a valid number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSaveBudget() {
        try {
            double income = Double.parseDouble(view.getIncomeInput());
            double wallet = Double.parseDouble(view.getWalletBalanceInput());
            int daysLeft = Integer.parseInt(view.getDaysLeftInput());
            double goal = Double.parseDouble(view.getSavingsGoalInput());

            if (income < 0 || daysLeft <= 0 || goal < 0) {
                JOptionPane.showMessageDialog(view,
                        "Income and savings goal must be >= 0, and days remaining must be > 0.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Map<String, String> rawLimits = view.getCategoryLimitInputs();
            Map<String, Double> parsedLimits = new LinkedHashMap<>();
            for (String cat : BudgetModel.CATEGORIES) {
                double val = Double.parseDouble(rawLimits.getOrDefault(cat, "0"));
                if (val < 0) {
                    JOptionPane.showMessageDialog(view, "Limit for " + cat + " cannot be negative.",
                            "Invalid Limit", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                parsedLimits.put(cat, val);
            }

            model.updateBudgetSettings(
                    view.getCurrencyInput(),
                    view.getTimeFrameInput(),
                    income,
                    wallet,
                    daysLeft,
                    goal,
                    parsedLimits
            );
            refreshView();
            JOptionPane.showMessageDialog(view, "Settings saved for " + model.getSelectedYearMonth() + ".");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter valid numbers for all numeric fields.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddExpense() {
        try {
            double amt = Double.parseDouble(view.getExpenseAmountInput());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(view, "Expense amount must be greater than zero.",
                        "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                return;
            }
            model.addExpense(
                    view.getExpenseCategoryInput(),
                    view.getExpenseDescriptionInput(),
                    amt,
                    view.getExpenseDateInput()
            );
            view.clearExpenseInputs();
            syncFormFromModel();
            refreshView();
            JOptionPane.showMessageDialog(view,
                    "Expense saved (" + model.getSelectedYearMonth() + "). Balance: " +
                            String.format("%,.2f %s", model.getWalletBalance(), model.getCurrency()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter a valid numeric amount.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleQuickUnidentified() {
        String amtText = view.getExpenseAmountInput();
        if (amtText.isEmpty()) {
            amtText = JOptionPane.showInputDialog(view,
                    "Enter unidentified expense amount (" + model.getCurrency() + "):",
                    "Unidentified Expense", JOptionPane.PLAIN_MESSAGE);
            if (amtText == null || amtText.trim().isEmpty()) return;
        }

        try {
            double amt = Double.parseDouble(amtText.trim());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(view, "Amount must be greater than zero.");
                return;
            }
            String desc = view.getExpenseDescriptionInput();
            if (desc.isEmpty()) desc = "Unidentified expense";

            model.addExpense("Unidentified", desc, amt, view.getExpenseDateInput());
            view.clearExpenseInputs();
            syncFormFromModel();
            refreshView();
            JOptionPane.showMessageDialog(view,
                    "Unidentified expense saved (" + model.getSelectedYearMonth() + "). Balance: " +
                            String.format("%,.2f %s", model.getWalletBalance(), model.getCurrency()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter a valid numeric amount.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteExpense() {
        Integer id = view.getSelectedExpenseId();
        if (id == null) {
            JOptionPane.showMessageDialog(view, "Select an expense row to delete.");
            return;
        }
        model.deleteExpenseById(id);
        syncFormFromModel();
        refreshView();
    }

    private void handleClearExpenses() {
        int confirm = JOptionPane.showConfirmDialog(view,
                "Clear expenses for " + model.getSelectedYearMonth() + " and restore their amounts to your balance?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            model.clearAllExpenses();
            syncFormFromModel();
            refreshView();
        }
    }

    private void syncFormFromModel() {
        if (!model.isLoggedIn()) return;
        Map<String, Double> limits = new LinkedHashMap<>();
        for (String cat : BudgetModel.CATEGORIES) {
            limits.put(cat, model.getCategoryLimit(cat));
        }
        view.syncFormFromState(
                model.getActiveUser(),
                model.getSelectedYear(),
                model.getSelectedMonth(),
                model.getTotalIncome(),
                model.getSavingsGoal(),
                limits
        );
    }

    public void refreshView() {
        if (!model.isLoggedIn()) return;
        Map<String, Double> limits = new LinkedHashMap<>();
        Map<String, Double> spent = new LinkedHashMap<>();
        for (String cat : BudgetModel.CATEGORIES) {
            limits.put(cat, model.getCategoryLimit(cat));
            spent.put(cat, model.getSpentInCategory(cat));
        }

        view.renderDashboard(
                model.getSelectedYearMonth(),
                model.getTimeFrame(),
                model.getCurrency(),
                model.getTotalIncome(),
                model.getWalletBalance(),
                model.getTotalSpent(),
                model.getRemainingFromIncome(),
                model.getDailySafeToSpend(),
                model.getTopSpendingCategory(),
                model.getThresholdAlerts(),
                model.getSavingsEstimateSummary(),
                limits,
                spent,
                model.getExpenses(),
                model.getTransactions(),
                model.getAllMonthlyStatuses()
        );
    }
}
