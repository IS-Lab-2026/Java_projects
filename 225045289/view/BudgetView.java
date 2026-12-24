package view;

import model.BudgetModel;
import model.Expense;
import model.TransactionRecord;
import model.UserAccount;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BudgetView extends JFrame {
    public static final String PAGE_HOME = "HOME";
    public static final String PAGE_BUDGET = "BUDGET";
    public static final String PAGE_EXPENSE = "EXPENSE";
    public static final String PAGE_EXPENSES_LIST = "EXPENSES_LIST";
    public static final String PAGE_TRANSACTIONS = "TRANSACTIONS";
    public static final String PAGE_MONTHLY_STATUS = "MONTHLY_STATUS";

    private final CardLayout rootLayout = new CardLayout();
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel rootContainer;
    private final JPanel pageContainer;

    private JTextField txtLoginIdOrEmail;
    private JPasswordField txtLoginPassword;
    private JButton btnLogin;

    private JTextField txtRegName;
    private JTextField txtRegEmail;
    private JPasswordField txtRegPassword;
    private JTextField txtRegIncomeWallet;
    private JButton btnSignUp;

    private JLabel lblActiveUserInfo;
    private JComboBox<Integer> cmbYear;
    private JComboBox<String> cmbMonth;
    private boolean updatingPeriodCombos = false;
    private JButton btnNextMonth;
    private JButton btnAddIncome;
    private JButton btnLogout;

    private JButton btnNavHome;
    private JButton btnNavMonthlyStatus;
    private JButton btnNavBudget;
    private JButton btnNavLogExpense;
    private JButton btnNavExpenses;
    private JButton btnNavTransactions;

    private JLabel lblHomePeriodTag;
    private JLabel lblHomeIncome;
    private JLabel lblHomeBalance;
    private JLabel lblHomeSpent;
    private JLabel lblHomeRemaining;
    private JLabel lblHomeDailySafe;
    private JLabel lblHomeTopDrain;
    private JLabel lblCompactAlerts;
    private JLabel lblCompactSavings;
    private DefaultTableModel homeCategoryModel;
    private JButton btnQuickExpense;
    private JButton btnQuickBudget;
    private JButton btnQuickMonthly;
    private JButton btnQuickTx;

    private JComboBox<String> cmbCurrency;
    private JComboBox<String> cmbTimeFrame;
    private JTextField txtIncome;
    private JTextField txtWalletBalance;
    private JTextField txtDaysLeft;
    private JTextField txtSavingsGoal;
    private final Map<String, JTextField> categoryLimitFields = new HashMap<>();
    private JButton btnSaveBudget;
    private JButton btnBackHomeFromBudget;

    private JComboBox<String> cmbExpenseCategory;
    private JTextField txtExpenseDesc;
    private JTextField txtExpenseAmount;
    private JTextField txtExpenseDate;
    private JLabel lblExpensePageBalance;
    private JLabel lblExpensePageRemaining;
    private JButton btnAddExpense;
    private JButton btnQuickUnidentified;

    private DefaultTableModel expenseTableModel;
    private JTable expenseTable;
    private JComboBox<String> cmbFilterCategory;
    private JButton btnDeleteExpense;
    private JButton btnClearExpenses;

    private DefaultTableModel transactionTableModel;
    private DefaultTableModel monthlyStatusModel;
    private JButton btnStartNextFromStatus;

    public BudgetView(int initialYear, int initialMonth) {
        setTitle("PocketPlan — Personal Wallet & Budget Assistant (MVC)");
        setSize(1240, 720);
        setMinimumSize(new Dimension(1060, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pageContainer = new JPanel(pageLayout);
        pageContainer.add(createHomePage(initialYear, initialMonth), PAGE_HOME);
        pageContainer.add(createBudgetSetupPage(), PAGE_BUDGET);
        pageContainer.add(createLogExpensePage(), PAGE_EXPENSE);
        pageContainer.add(createExpensesListPage(), PAGE_EXPENSES_LIST);
        pageContainer.add(createTransactionHistoryPage(), PAGE_TRANSACTIONS);
        pageContainer.add(createMonthlyStatusPage(), PAGE_MONTHLY_STATUS);

        rootContainer = new JPanel(rootLayout);
        rootContainer.add(createAuthScreen(), "AUTH");
        rootContainer.add(createMainAppShell(initialYear, initialMonth), "APP");
        setContentPane(rootContainer);

        showAuthScreen();
    }

    public void showAuthScreen() {
        txtLoginPassword.setText("");
        rootLayout.show(rootContainer, "AUTH");
    }

    public void showAppScreen(String pageName) {
        pageLayout.show(pageContainer, pageName);
        rootLayout.show(rootContainer, "APP");
    }

    public void openPage(String pageName) {
        pageLayout.show(pageContainer, pageName);
    }

    public void onLogin(ActionListener l) { btnLogin.addActionListener(l); }
    public void onSignUp(ActionListener l) { btnSignUp.addActionListener(l); }
    public void onLogout(ActionListener l) { btnLogout.addActionListener(l); }
    public void onAddIncome(ActionListener l) { btnAddIncome.addActionListener(l); }
    public void onStartNextMonth(ActionListener l) {
        btnNextMonth.addActionListener(l);
        btnStartNextFromStatus.addActionListener(l);
    }
    public void onPeriodChanged(ActionListener l) {
        cmbYear.addActionListener(l);
        cmbMonth.addActionListener(l);
    }
    public void onNavigate(String page, ActionListener l) {
        if (PAGE_HOME.equals(page)) btnNavHome.addActionListener(l);
        else if (PAGE_MONTHLY_STATUS.equals(page)) {
            btnNavMonthlyStatus.addActionListener(l);
            btnQuickMonthly.addActionListener(l);
        } else if (PAGE_BUDGET.equals(page)) {
            btnNavBudget.addActionListener(l);
            btnQuickBudget.addActionListener(l);
            btnBackHomeFromBudget.addActionListener(e -> openPage(PAGE_HOME));
        } else if (PAGE_EXPENSE.equals(page)) {
            btnNavLogExpense.addActionListener(l);
            btnQuickExpense.addActionListener(l);
        } else if (PAGE_EXPENSES_LIST.equals(page)) {
            btnNavExpenses.addActionListener(l);
        } else if (PAGE_TRANSACTIONS.equals(page)) {
            btnNavTransactions.addActionListener(l);
            btnQuickTx.addActionListener(l);
        }
    }
    public void onSaveBudget(ActionListener l) { btnSaveBudget.addActionListener(l); }
    public void onAddExpense(ActionListener l) { btnAddExpense.addActionListener(l); }
    public void onQuickUnidentified(ActionListener l) { btnQuickUnidentified.addActionListener(l); }
    public void onDeleteExpense(ActionListener l) { btnDeleteExpense.addActionListener(l); }
    public void onClearExpenses(ActionListener l) { btnClearExpenses.addActionListener(l); }
    public void onFilterExpenses(ActionListener l) { cmbFilterCategory.addActionListener(l); }

    public boolean isUpdatingPeriodCombos() { return updatingPeriodCombos; }

    public String getLoginIdentifier() { return txtLoginIdOrEmail.getText().trim(); }
    public String getLoginPassword() { return new String(txtLoginPassword.getPassword()); }
    public void clearLoginFields() {
        txtLoginIdOrEmail.setText("");
        txtLoginPassword.setText("");
    }

    public String getRegName() { return txtRegName.getText().trim(); }
    public String getRegEmail() { return txtRegEmail.getText().trim(); }
    public String getRegPassword() { return new String(txtRegPassword.getPassword()); }
    public String getRegInitialAmountText() { return txtRegIncomeWallet.getText().trim(); }
    public void clearRegPassword() { txtRegPassword.setText(""); }

    public Integer getSelectedYearInput() { return (Integer) cmbYear.getSelectedItem(); }
    public int getSelectedMonthInput() { return cmbMonth.getSelectedIndex() + 1; }

    public String getCurrencyInput() { return (String) cmbCurrency.getSelectedItem(); }
    public String getTimeFrameInput() { return (String) cmbTimeFrame.getSelectedItem(); }
    public String getIncomeInput() { return txtIncome.getText().trim(); }
    public String getWalletBalanceInput() { return txtWalletBalance.getText().trim(); }
    public String getDaysLeftInput() { return txtDaysLeft.getText().trim(); }
    public String getSavingsGoalInput() { return txtSavingsGoal.getText().trim(); }
    public Map<String, String> getCategoryLimitInputs() {
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, JTextField> e : categoryLimitFields.entrySet()) {
            map.put(e.getKey(), e.getValue().getText().trim());
        }
        return map;
    }

    public String getExpenseCategoryInput() { return (String) cmbExpenseCategory.getSelectedItem(); }
    public String getExpenseDescriptionInput() { return txtExpenseDesc.getText().trim(); }
    public String getExpenseAmountInput() { return txtExpenseAmount.getText().trim(); }
    public String getExpenseDateInput() { return txtExpenseDate.getText().trim(); }
    public void clearExpenseInputs() {
        txtExpenseDesc.setText("");
        txtExpenseAmount.setText("");
    }

    public String getExpenseFilterCategory() { return (String) cmbFilterCategory.getSelectedItem(); }

    public Integer getSelectedExpenseId() {
        int row = expenseTable.getSelectedRow();
        if (row == -1) return null;
        return (int) expenseTableModel.getValueAt(row, 0);
    }

    public void syncPeriodCombos(int year, int month) {
        updatingPeriodCombos = true;
        try {
            boolean found = false;
            for (int i = 0; i < cmbYear.getItemCount(); i++) {
                if (cmbYear.getItemAt(i).equals(year)) {
                    found = true;
                    break;
                }
            }
            if (!found) cmbYear.addItem(year);
            cmbYear.setSelectedItem(year);
            cmbMonth.setSelectedIndex(month - 1);
        } finally {
            updatingPeriodCombos = false;
        }
    }

    public void syncFormFromState(UserAccount user, int year, int month,
                                  double monthIncome, double monthGoal,
                                  Map<String, Double> limits) {
        if (user == null) return;
        lblActiveUserInfo.setText(String.format("%s (%s)", user.getFullName(), user.getPocketPlanId()));
        syncPeriodCombos(year, month);

        cmbCurrency.setSelectedItem(user.getCurrency());
        cmbTimeFrame.setSelectedItem(user.getTimeFrame());
        txtIncome.setText(String.valueOf(monthIncome));
        txtWalletBalance.setText(String.valueOf(user.getWalletBalance()));
        txtDaysLeft.setText(String.valueOf(user.getDaysLeft()));
        txtSavingsGoal.setText(String.valueOf(monthGoal));

        for (String cat : BudgetModel.CATEGORIES) {
            JTextField tf = categoryLimitFields.get(cat);
            if (tf != null) {
                tf.setText(String.valueOf(limits.getOrDefault(cat, 0.0)));
            }
        }
    }

    public void renderDashboard(String yearMonth, String timeFrame, String currency,
                                double income, double balance, double spent,
                                double remaining, double dailySafe, String topDrain,
                                List<String> alerts, String savingsSummary,
                                Map<String, Double> catLimits, Map<String, Double> catSpent,
                                List<Expense> expenses, List<TransactionRecord> transactions,
                                List<BudgetModel.MonthlyStatusRow> monthlyStatuses) {
        lblHomePeriodTag.setText("Active Month: " + yearMonth + "  |  Cycle: " + timeFrame);
        lblHomeIncome.setText(String.format("%,.2f %s", income, currency));
        lblHomeBalance.setText(String.format("%,.2f %s", balance, currency));
        lblHomeSpent.setText(String.format("%,.2f %s", spent, currency));
        lblHomeRemaining.setText(String.format("%,.2f %s", remaining, currency));
        lblHomeDailySafe.setText(String.format("%,.2f %s/day", dailySafe, currency));

        lblExpensePageBalance.setText(String.format("%,.2f %s", balance, currency));
        lblExpensePageRemaining.setText(String.format("%,.2f %s", remaining, currency));
        lblHomeTopDrain.setText("Top Drain: " + topDrain);

        StringBuilder alertHtml = new StringBuilder("<html>");
        int shown = Math.min(2, alerts.size());
        for (int i = 0; i < shown; i++) {
            alertHtml.append("• ").append(escapeHtml(alerts.get(i)));
            if (i < shown - 1) alertHtml.append("<br>");
        }
        alertHtml.append("</html>");
        lblCompactAlerts.setText(alertHtml.toString());
        lblCompactSavings.setText("<html>" + escapeHtml(savingsSummary) + "</html>");

        homeCategoryModel.setRowCount(0);
        for (String cat : BudgetModel.CATEGORIES) {
            double lim = catLimits.getOrDefault(cat, 0.0);
            double sp = catSpent.getOrDefault(cat, 0.0);
            double pct = (lim > 0) ? (sp / lim) * 100.0 : 0.0;
            String st = (lim <= 0) ? "No Limit" : (pct >= 100.0) ? "Overspent" : (pct >= 80.0) ? "Caution" : "OK";
            homeCategoryModel.addRow(new Object[]{
                cat, String.format("%,.2f", lim), String.format("%,.2f", sp), pct, st
            });
        }

        expenseTableModel.setRowCount(0);
        String filter = getExpenseFilterCategory();
        for (Expense exp : expenses) {
            if (filter == null || "All".equals(filter) || exp.getCategory().equalsIgnoreCase(filter)) {
                expenseTableModel.addRow(new Object[]{
                    exp.getId(), exp.getDate(), exp.getCategory(), exp.getDescription(),
                    String.format("%,.2f %s", exp.getAmount(), currency)
                });
            }
        }

        transactionTableModel.setRowCount(0);
        for (TransactionRecord tr : transactions) {
            String sign = "INCOME".equalsIgnoreCase(tr.getType()) ? "+" : "-";
            transactionTableModel.addRow(new Object[]{
                tr.getId(), tr.getTimestamp(), tr.getType(), tr.getCategory(), tr.getDescription(),
                String.format("%s%,.2f %s", sign, tr.getAmount(), currency),
                String.format("%,.2f %s", tr.getBalanceAfter(), currency)
            });
        }

        monthlyStatusModel.setRowCount(0);
        for (BudgetModel.MonthlyStatusRow row : monthlyStatuses) {
            monthlyStatusModel.addRow(new Object[]{
                row.yearMonth,
                String.format("%,.2f %s", row.income, currency),
                String.format("%,.2f %s", row.spent, currency),
                String.format("%,.2f %s", row.remaining, currency),
                row.status
            });
        }
    }

    private JPanel createAuthScreen() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel wrapper = new JPanel(new BorderLayout(16, 16));
        wrapper.setPreferredSize(new Dimension(860, 430));

        JLabel title = new JLabel("PocketPlan", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel subtitle = new JLabel(
                "Sign in with your PocketPlan ID or Email & Password, or create an account to receive a PocketPlan ID.",
                SwingConstants.CENTER
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        header.add(title);
        header.add(subtitle);
        wrapper.add(header, BorderLayout.NORTH);

        JPanel formsGrid = new JPanel(new GridLayout(1, 2, 20, 0));

        JPanel signInBox = new JPanel(new GridBagLayout());
        signInBox.setBorder(new SectionBorder("Sign In"));
        GridBagConstraints sGbc = defaultGbc();
        txtLoginIdOrEmail = new JTextField();
        txtLoginPassword = new JPasswordField();
        btnLogin = makeButton("Sign In", true);
        addRow(signInBox, sGbc, 0, "PocketPlan ID or Email:", txtLoginIdOrEmail);
        addRow(signInBox, sGbc, 1, "Password:", txtLoginPassword);
        sGbc.gridx = 0; sGbc.gridy = 2; sGbc.gridwidth = 2; sGbc.weightx = 1.0;
        sGbc.insets = new Insets(14, 4, 4, 4);
        signInBox.add(btnLogin, sGbc);

        JPanel signUpBox = new JPanel(new GridBagLayout());
        signUpBox.setBorder(new SectionBorder("Create Account"));
        GridBagConstraints rGbc = defaultGbc();
        txtRegName = new JTextField();
        txtRegEmail = new JTextField();
        txtRegPassword = new JPasswordField();
        txtRegIncomeWallet = new JTextField("150000");
        btnSignUp = makeButton("Sign Up & Get PocketPlan ID", true);
        addRow(signUpBox, rGbc, 0, "Full Name:", txtRegName);
        addRow(signUpBox, rGbc, 1, "Email Address:", txtRegEmail);
        addRow(signUpBox, rGbc, 2, "Password (4+ chars):", txtRegPassword);
        addRow(signUpBox, rGbc, 3, "Starting Income / Balance:", txtRegIncomeWallet);
        rGbc.gridx = 0; rGbc.gridy = 4; rGbc.gridwidth = 2; rGbc.weightx = 1.0;
        rGbc.insets = new Insets(12, 4, 4, 4);
        signUpBox.add(btnSignUp, rGbc);

        formsGrid.add(signInBox);
        formsGrid.add(signUpBox);
        wrapper.add(formsGrid, BorderLayout.CENTER);

        outer.add(wrapper);
        return outer;
    }

    private JPanel createMainAppShell(int initialYear, int initialMonth) {
        JPanel shell = new JPanel(new BorderLayout(8, 8));
        shell.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        lblActiveUserInfo = new JLabel("PocketPlan ID: -");
        lblActiveUserInfo.setFont(new Font("SansSerif", Font.BOLD, 12));
        topRow.add(lblActiveUserInfo);

        topRow.add(new JLabel(" | Year:"));
        cmbYear = new JComboBox<>();
        int currentYr = LocalDate.now().getYear();
        for (int y = currentYr - 2; y <= currentYr + 3; y++) cmbYear.addItem(y);
        cmbYear.setSelectedItem(initialYear);
        topRow.add(cmbYear);

        topRow.add(new JLabel("Month:"));
        cmbMonth = new JComboBox<>(BudgetModel.MONTH_NAMES);
        cmbMonth.setSelectedIndex(initialMonth - 1);
        topRow.add(cmbMonth);

        btnNextMonth = makeButton("Start Next Month", false);
        btnAddIncome = makeButton("+ Add Income", true);
        btnLogout = makeButton("Sign Out", false);
        topRow.add(btnNextMonth);
        topRow.add(btnAddIncome);
        topRow.add(btnLogout);

        JPanel navRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btnNavHome = makeButton("Home", false);
        btnNavMonthlyStatus = makeButton("Monthly Status", false);
        btnNavBudget = makeButton("Budget & Categories", false);
        btnNavLogExpense = makeButton("Log Expense", false);
        btnNavExpenses = makeButton("Expenses List", false);
        btnNavTransactions = makeButton("Transaction History", false);

        navRow.add(btnNavHome);
        navRow.add(btnNavMonthlyStatus);
        navRow.add(btnNavBudget);
        navRow.add(btnNavLogExpense);
        navRow.add(btnNavExpenses);
        navRow.add(btnNavTransactions);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        headerPanel.add(topRow);
        headerPanel.add(navRow);

        shell.add(headerPanel, BorderLayout.NORTH);
        shell.add(pageContainer, BorderLayout.CENTER);
        return shell;
    }

    private JPanel createHomePage(int initialYear, int initialMonth) {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(new EmptyBorder(4, 0, 0, 0));

        lblHomePeriodTag = new JLabel("Active Month: " + BudgetModel.formatYearMonth(initialYear, initialMonth));
        lblHomePeriodTag.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 8, 0));
        lblHomeIncome = new JLabel("0.00", SwingConstants.CENTER);
        lblHomeBalance = new JLabel("0.00", SwingConstants.CENTER);
        lblHomeSpent = new JLabel("0.00", SwingConstants.CENTER);
        lblHomeRemaining = new JLabel("0.00", SwingConstants.CENTER);
        lblHomeDailySafe = new JLabel("0.00", SwingConstants.CENTER);

        statsGrid.add(buildMetricTile("Month Income", lblHomeIncome));
        statsGrid.add(buildMetricTile("Current Balance", lblHomeBalance));
        statsGrid.add(buildMetricTile("Month Spent", lblHomeSpent));
        statsGrid.add(buildMetricTile("Remaining Budget", lblHomeRemaining));
        statsGrid.add(buildMetricTile("Daily Safe-to-Spend", lblHomeDailySafe));

        JPanel northGroup = new JPanel(new BorderLayout(6, 6));
        northGroup.add(lblHomePeriodTag, BorderLayout.NORTH);
        northGroup.add(statsGrid, BorderLayout.CENTER);
        page.add(northGroup, BorderLayout.NORTH);

        JPanel centerGrid = new JPanel(new GridBagLayout());
        GridBagConstraints cGbc = new GridBagConstraints();
        cGbc.insets = new Insets(0, 0, 0, 12);
        cGbc.fill = GridBagConstraints.BOTH;
        cGbc.gridy = 0;

        JPanel catCard = new JPanel(new BorderLayout(6, 6));
        catCard.setBorder(new SectionBorder("Category Spending Summary"));
        homeCategoryModel = new DefaultTableModel(
                new String[]{"Category", "Limit", "Spent", "Usage", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable catTable = new JTable(homeCategoryModel);
        catTable.setRowHeight(28);
        catTable.setShowGrid(false);
        catTable.getColumnModel().getColumn(3).setCellRenderer(new UsageBarRenderer());
        catTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCenterRenderer());
        catCard.add(new JScrollPane(catTable), BorderLayout.CENTER);

        cGbc.gridx = 0; cGbc.weightx = 0.65; cGbc.weighty = 1.0;
        centerGrid.add(catCard, cGbc);

        JPanel rightSide = new JPanel(new GridLayout(3, 1, 8, 8));

        JPanel compactAlertBox = new JPanel(new BorderLayout(4, 4));
        compactAlertBox.setBorder(new SectionBorder("Spending Alerts"));
        lblHomeTopDrain = new JLabel("Top Drain: None");
        lblHomeTopDrain.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblCompactAlerts = new JLabel("<html>All categories within safe limits.</html>");
        lblCompactAlerts.setFont(new Font("SansSerif", Font.PLAIN, 12));
        compactAlertBox.add(lblHomeTopDrain, BorderLayout.NORTH);
        compactAlertBox.add(lblCompactAlerts, BorderLayout.CENTER);

        JPanel compactSavingsBox = new JPanel(new BorderLayout(4, 4));
        compactSavingsBox.setBorder(new SectionBorder("Savings Goal"));
        lblCompactSavings = new JLabel("<html>Set a savings goal to track progress.</html>");
        lblCompactSavings.setFont(new Font("SansSerif", Font.PLAIN, 12));
        compactSavingsBox.add(lblCompactSavings, BorderLayout.CENTER);

        JPanel quickActionsCard = new JPanel(new GridLayout(2, 2, 8, 8));
        quickActionsCard.setBorder(new SectionBorder("Quick Actions"));
        btnQuickExpense = makeButton("+ Log Expense", true);
        btnQuickBudget = makeButton("Edit Budget", false);
        btnQuickMonthly = makeButton("Monthly Status", false);
        btnQuickTx = makeButton("Transactions", false);
        quickActionsCard.add(btnQuickExpense);
        quickActionsCard.add(btnQuickBudget);
        quickActionsCard.add(btnQuickMonthly);
        quickActionsCard.add(btnQuickTx);

        rightSide.add(compactAlertBox);
        rightSide.add(compactSavingsBox);
        rightSide.add(quickActionsCard);

        cGbc.gridx = 1; cGbc.weightx = 0.35; cGbc.insets = new Insets(0, 0, 0, 0);
        centerGrid.add(rightSide, cGbc);

        page.add(centerGrid, BorderLayout.CENTER);
        return page;
    }

    private JPanel createBudgetSetupPage() {
        JPanel page = new JPanel(new GridLayout(1, 2, 14, 0));
        page.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel leftSettings = new JPanel(new GridBagLayout());
        leftSettings.setBorder(new SectionBorder("Month Income, Balance, Currency & Goal"));
        GridBagConstraints lGbc = defaultGbc();

        cmbCurrency = new JComboBox<>(BudgetModel.CURRENCIES);
        cmbTimeFrame = new JComboBox<>(BudgetModel.TIME_FRAMES);
        cmbTimeFrame.addActionListener(e -> {
            String sel = (String) cmbTimeFrame.getSelectedItem();
            if (sel != null) txtDaysLeft.setText(String.valueOf(BudgetModel.getDefaultDaysForTimeFrame(sel)));
        });

        txtIncome = new JTextField();
        txtWalletBalance = new JTextField();
        txtDaysLeft = new JTextField();
        txtSavingsGoal = new JTextField();

        addRow(leftSettings, lGbc, 0, "Currency:", cmbCurrency);
        addRow(leftSettings, lGbc, 1, "Time Frame:", cmbTimeFrame);
        addRow(leftSettings, lGbc, 2, "Month Income:", txtIncome);
        addRow(leftSettings, lGbc, 3, "Current Balance:", txtWalletBalance);
        addRow(leftSettings, lGbc, 4, "Days Remaining:", txtDaysLeft);
        addRow(leftSettings, lGbc, 5, "Savings Goal:", txtSavingsGoal);

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnBackHomeFromBudget = makeButton("Back to Home", false);
        btnSaveBudget = makeButton("Save Changes", true);
        actionRow.add(btnBackHomeFromBudget);
        actionRow.add(btnSaveBudget);

        lGbc.gridx = 0; lGbc.gridy = 6; lGbc.gridwidth = 2; lGbc.weightx = 1.0;
        lGbc.insets = new Insets(14, 4, 4, 4);
        leftSettings.add(actionRow, lGbc);

        JPanel rightLimits = new JPanel(new GridBagLayout());
        rightLimits.setBorder(new SectionBorder("Category Spending Limits (Selected Month)"));
        GridBagConstraints rGbc = defaultGbc();
        int row = 0;
        for (String cat : BudgetModel.CATEGORIES) {
            JTextField field = new JTextField();
            categoryLimitFields.put(cat, field);
            addRow(rightLimits, rGbc, row++, cat + " Limit:", field);
        }

        page.add(leftSettings);
        page.add(rightLimits);
        return page;
    }

    private JPanel createLogExpensePage() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBorder(new EmptyBorder(8, 36, 8, 36));

        JPanel statusBar = new JPanel(new GridLayout(1, 2, 14, 0));
        lblExpensePageBalance = new JLabel("0.00", SwingConstants.CENTER);
        lblExpensePageRemaining = new JLabel("0.00", SwingConstants.CENTER);
        statusBar.add(buildMetricTile("Current Balance", lblExpensePageBalance));
        statusBar.add(buildMetricTile("Remaining Month Budget", lblExpensePageRemaining));
        page.add(statusBar, BorderLayout.NORTH);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBorder(new SectionBorder("Record Expense or Unidentified Spending"));
        GridBagConstraints fGbc = defaultGbc();

        cmbExpenseCategory = new JComboBox<>(BudgetModel.CATEGORIES);
        txtExpenseDesc = new JTextField();
        txtExpenseAmount = new JTextField();
        txtExpenseDate = new JTextField(LocalDate.now().toString());

        addRow(formCard, fGbc, 0, "Category:", cmbExpenseCategory);
        addRow(formCard, fGbc, 1, "Description (optional):", txtExpenseDesc);
        addRow(formCard, fGbc, 2, "Amount:", txtExpenseAmount);
        addRow(formCard, fGbc, 3, "Date (YYYY-MM-DD):", txtExpenseDate);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnAddExpense = makeButton("Save Expense", true);
        btnQuickUnidentified = makeButton("Log as Unidentified", false);
        btnRow.add(btnAddExpense);
        btnRow.add(btnQuickUnidentified);

        fGbc.gridx = 0; fGbc.gridy = 4; fGbc.gridwidth = 2; fGbc.weightx = 1.0;
        fGbc.insets = new Insets(14, 4, 4, 4);
        formCard.add(btnRow, fGbc);

        page.add(formCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel createExpensesListPage() {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBorder(new SectionBorder("Filter & Manage Expenses (Selected Month)"));

        toolbar.add(new JLabel("Category:"));
        cmbFilterCategory = new JComboBox<>();
        cmbFilterCategory.addItem("All");
        for (String cat : BudgetModel.CATEGORIES) cmbFilterCategory.addItem(cat);
        toolbar.add(cmbFilterCategory);

        btnDeleteExpense = makeButton("Delete Selected", false);
        btnClearExpenses = makeButton("Clear All", false);
        toolbar.add(btnDeleteExpense);
        toolbar.add(btnClearExpenses);
        page.add(toolbar, BorderLayout.NORTH);

        expenseTableModel = new DefaultTableModel(
                new String[]{"ID", "Date", "Category", "Description", "Amount"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        expenseTable = new JTable(expenseTableModel);
        expenseTable.setRowHeight(25);
        page.add(new JScrollPane(expenseTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel createTransactionHistoryPage() {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel top = new JPanel(new BorderLayout(6, 4));
        top.setBorder(new SectionBorder("Wallet & Balance Transaction History (Selected Month)"));
        JLabel note = new JLabel("Shows every income addition, expense, unidentified expense, or refund with the balance right after.");
        note.setBorder(new EmptyBorder(2, 4, 4, 4));
        top.add(note, BorderLayout.CENTER);
        page.add(top, BorderLayout.NORTH);

        transactionTableModel = new DefaultTableModel(
                new String[]{"#", "Timestamp", "Type", "Category", "Description", "Change", "Balance After"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable txTable = new JTable(transactionTableModel);
        txTable.setRowHeight(25);
        page.add(new JScrollPane(txTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel createMonthlyStatusPage() {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        top.setBorder(new SectionBorder("Monthly Status Across Months & Years"));
        btnStartNextFromStatus = makeButton("Start Next Month", true);
        top.add(btnStartNextFromStatus);
        page.add(top, BorderLayout.NORTH);

        monthlyStatusModel = new DefaultTableModel(
                new String[]{"Year-Month", "Month Income", "Total Spent", "Remaining", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable statusTable = new JTable(monthlyStatusModel);
        statusTable.setRowHeight(26);
        statusTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCenterRenderer());
        page.add(new JScrollPane(statusTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel buildMetricTile(String title, JLabel valLabel) {
        JPanel box = new JPanel(new BorderLayout(4, 4));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(185, 192, 202)),
                new EmptyBorder(8, 8, 8, 8)
        ));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        valLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        box.add(t, BorderLayout.NORTH);
        box.add(valLabel, BorderLayout.CENTER);
        return box;
    }

    private static JButton makeButton(String label, boolean bold) {
        JButton b = new JButton(label);
        b.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static GridBagConstraints defaultGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0.0; gbc.gridwidth = 1;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(field, gbc);
    }

    private static class UsageBarRenderer extends JProgressBar implements javax.swing.table.TableCellRenderer {
        public UsageBarRenderer() {
            super(0, 100);
            setStringPainted(true);
            setBorderPainted(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            double pct = (value instanceof Number) ? ((Number) value).doubleValue() : 0.0;
            int clamped = (int) Math.max(0, Math.min(100, Math.round(pct)));
            setValue(clamped);
            setString(String.format("%.1f%%", pct));
            return this;
        }
    }

    private static class StatusCenterRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            return this;
        }
    }

    private static class SectionBorder extends javax.swing.border.CompoundBorder {
        public SectionBorder(String title) {
            super(
                    BorderFactory.createLineBorder(new Color(185, 192, 202), 1),
                    BorderFactory.createTitledBorder(
                            new EmptyBorder(6, 8, 6, 8),
                            title,
                            TitledBorder.LEFT,
                            TitledBorder.TOP,
                            new Font("SansSerif", Font.BOLD, 12)
                    )
            );
        }
    }
}
