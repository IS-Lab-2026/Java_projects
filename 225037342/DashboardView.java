package personalexpensetracker.view;

import personalexpensetracker.controller.TrackerController;
import personalexpensetracker.model.*;
import personalexpensetracker.model.DataStore;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

public class DashboardView extends JFrame {
    private final TrackerController controller;
    private final DefaultTableModel txModel = new DefaultTableModel(
            new Object[]{"Type", "Category", "Amount (RWF)", "Date", "Description"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel catModel = new DefaultTableModel(
            new Object[]{"Category"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel budgetModel = new DefaultTableModel(
            new Object[]{"Category", "Month", "Limit (RWF)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable txTable = new JTable(txModel);
    private final JTable catTable = new JTable(catModel);
    private final JTable budgetTable = new JTable(budgetModel);
    private final JComboBox<String> txCategory = new JComboBox<>();
    private final JComboBox<String> budgetCategory = new JComboBox<>();
    private final JLabel incomeLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel expenseLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel balanceLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel reportLabel = new JLabel("", SwingConstants.CENTER);

    public DashboardView(String username) {
        controller = new TrackerController(DataStore.getInstance(), this, username);
        setTitle("Personal Expense Tracker - " + username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardTab());
        tabs.addTab("Transactions", transactionsTab());
        tabs.addTab("Categories", categoriesTab());
        tabs.addTab("Budgets", budgetsTab());
        tabs.addTab("Reports", reportsTab());

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { new LoginView().setVisible(true); dispose(); });
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(new JLabel("Welcome, " + username), BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);
        add(header, BorderLayout.NORTH); add(tabs, BorderLayout.CENTER);
        refresh();
    }

    private JPanel dashboardTab() {
        JPanel p = new JPanel(new GridLayout(1, 3, 15, 15));
        p.setBorder(BorderFactory.createEmptyBorder(35, 25, 35, 25));
        for (JLabel label : new JLabel[]{incomeLabel, expenseLabel, balanceLabel}) {
            label.setFont(new Font("Arial", Font.BOLD, 18));
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            p.add(label);
        }
        return p;
    }
    private JPanel transactionsTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> type = new JComboBox<>(new String[]{"INCOME", "EXPENSE"});
        JTextField amount = new JTextField(8);
        JTextField date = new JTextField(LocalDate.now().toString(), 10);
        JTextField desc = new JTextField(12);
        JButton add = new JButton("Add transaction");
        JButton delete = new JButton("Delete selected");
        form.add(new JLabel("Type")); form.add(type);
        form.add(new JLabel("Category")); form.add(txCategory);
        form.add(new JLabel("Amount")); form.add(amount);
        form.add(new JLabel("Date YYYY-MM-DD")); form.add(date);
        form.add(new JLabel("Description")); form.add(desc);
        form.add(add); form.add(delete);
        p.add(form, BorderLayout.NORTH); p.add(new JScrollPane(txTable), BorderLayout.CENTER);
        add.addActionListener(e -> runSafely(() -> controller.addTransaction(
                (String) type.getSelectedItem(), (String) txCategory.getSelectedItem(),
                amount.getText(), date.getText(), desc.getText())));
        delete.addActionListener(e -> {
            int row = txTable.getSelectedRow();
            if (row < 0) { error("Select a transaction first."); return; }
            runSafely(() -> controller.deleteTransaction(row));
        });
        return p;
    }
    private JPanel categoriesTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        JTextField name = new JTextField(20);
        JButton add = new JButton("Add category"), delete = new JButton("Delete selected");
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Category name")); form.add(name); form.add(add); form.add(delete);
        p.add(form, BorderLayout.NORTH); p.add(new JScrollPane(catTable), BorderLayout.CENTER);
        add.addActionListener(e -> runSafely(() -> controller.addCategory(name.getText())));
        delete.addActionListener(e -> {
            int row = catTable.getSelectedRow();
            if (row < 0) { error("Select a category first."); return; }
            runSafely(() -> controller.deleteCategory((String) catModel.getValueAt(row, 0)));
        });
        return p;
    }
    private JPanel budgetsTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        JTextField month = new JTextField(YearMonth.now().toString(), 8);
        JTextField limit = new JTextField(9);
        JButton save = new JButton("Save budget");
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Category")); form.add(budgetCategory);
        form.add(new JLabel("Month YYYY-MM")); form.add(month);
        form.add(new JLabel("Limit RWF")); form.add(limit); form.add(save);
        p.add(form, BorderLayout.NORTH); p.add(new JScrollPane(budgetTable), BorderLayout.CENTER);
        save.addActionListener(e -> runSafely(() -> controller.saveBudget(
                (String) budgetCategory.getSelectedItem(), month.getText(), limit.getText())));
        return p;
    }
    private JPanel reportsTab() {
        JPanel p = new JPanel(new BorderLayout());
        reportLabel.setFont(new Font("Arial", Font.BOLD, 20));
        p.add(reportLabel, BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh report");
        refresh.addActionListener(e -> refresh());
        p.add(refresh, BorderLayout.SOUTH);
        return p;
    }
    public void refresh() {
        catModel.setRowCount(0); txModel.setRowCount(0); budgetModel.setRowCount(0);
        txCategory.removeAllItems(); budgetCategory.removeAllItems();
        for (Category c : controller.categories()) {
            catModel.addRow(new Object[]{c.getName()});
            txCategory.addItem(c.getName()); budgetCategory.addItem(c.getName());
        }
        double income = 0, expense = 0;
        for (Transaction t : controller.transactions()) {
            txModel.addRow(new Object[]{t.getType(), t.getCategory(),
                    String.format("%,.2f", t.getAmount()), t.getDate(), t.getDescription()});
            if ("INCOME".equals(t.getType())) income += t.getAmount();
            else expense += t.getAmount();
        }
        for (Budget b : controller.budgets())
            budgetModel.addRow(new Object[]{b.getCategory(), b.getMonth(),
                    String.format("%,.2f", b.getLimit())});
        incomeLabel.setText("Income: " + String.format("%,.2f RWF", income));
        expenseLabel.setText("Expenses: " + String.format("%,.2f RWF", expense));
        balanceLabel.setText("Balance: " + String.format("%,.2f RWF", income - expense));
        reportLabel.setText(controller.report());
    }
    private void runSafely(Runnable action) {
        try { action.run(); }
        catch (Exception ex) { error(ex.getMessage() == null ? "Invalid input." : ex.getMessage()); }
    }
    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Personal Expense Tracker",
                JOptionPane.ERROR_MESSAGE);
    }
}

