package edu.unibank.view;

import edu.unibank.controller.AppContext;
import edu.unibank.controller.BankingException;
import edu.unibank.controller.WalletController.WalletSummary;
import edu.unibank.model.Student;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ExecutionException;

/**
 * Screen 2: Campus Wallet Dashboard (JFrame).
 * Shows current balance, monthly budget progress bar, quick deposits,
 * peer-to-peer transfers, and navigation to Micro-Loans and Activity Ledger.
 */
public class DashboardFrame extends JFrame {

    private final AppContext context;
    private Student currentStudent;

    private final JLabel studentGreeting = new JLabel();
    private final JLabel balanceLabel = new JLabel("RWF 0");
    private final JProgressBar budgetBar = new JProgressBar(0, 100);
    private final JLabel budgetDetailLabel = new JLabel("Loading monthly budget...");

    private final JButton depositBtn = UIStyle.accentButton("Quick Deposit (Stipend / Wages)");
    private final JButton transferBtn = UIStyle.primaryButton("Campus Peer Transfer");
    private final JButton loanCenterBtn = UIStyle.secondaryButton("Zero-Interest Micro-Loan Center");
    private final JButton ledgerBtn = UIStyle.secondaryButton("Clear Activity Ledger");
    private final JButton signOutBtn = UIStyle.secondaryButton("Sign Out");

    public DashboardFrame(AppContext context, Student student) {
        super("UniBank — Campus Wallet Dashboard");
        this.context = context;
        this.currentStudent = student;
        initUI();
        refreshWallet();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_LIGHT);

        // Top Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);

        JLabel brand = new JLabel("UNIBANK — Campus Wallet");
        brand.setFont(UIStyle.TITLE_FONT);
        brand.setForeground(Color.WHITE);

        studentGreeting.setText("Welcome, " + currentStudent.getName() + " (" + currentStudent.getStudentId() + ")");
        studentGreeting.setFont(UIStyle.BODY_FONT);
        studentGreeting.setForeground(new Color(203, 213, 225));

        leftHeader.add(brand);
        leftHeader.add(Box.createVerticalStrut(4));
        leftHeader.add(studentGreeting);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(signOutBtn, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Main Content
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UIStyle.BG_LIGHT);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        // Balance + Budget Row
        JPanel summaryRow = new JPanel(new GridLayout(1, 2, 16, 0));
        summaryRow.setOpaque(false);
        summaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        // Wallet Balance Card
        JPanel balanceCard = UIStyle.cardPanel();
        balanceCard.setLayout(new BoxLayout(balanceCard, BoxLayout.Y_AXIS));
        JLabel balTitle = UIStyle.mutedLabel("Available Campus Balance");
        balanceLabel.setFont(UIStyle.BALANCE_FONT);
        balanceLabel.setForeground(UIStyle.NAVY);
        JLabel zeroFeeNote = UIStyle.mutedLabel("Zero-fee account • Overdraft protection active");
        balanceCard.add(balTitle);
        balanceCard.add(Box.createVerticalStrut(8));
        balanceCard.add(balanceLabel);
        balanceCard.add(Box.createVerticalStrut(8));
        balanceCard.add(zeroFeeNote);

        // Monthly Budget Progress Card
        JPanel budgetCard = UIStyle.cardPanel();
        budgetCard.setLayout(new BoxLayout(budgetCard, BoxLayout.Y_AXIS));
        JLabel budTitle = UIStyle.mutedLabel("Monthly Budget Allowance");
        budgetBar.setStringPainted(true);
        budgetBar.setPreferredSize(new Dimension(280, 34));
        budgetBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        budgetBar.setForeground(UIStyle.TEAL);
        budgetDetailLabel.setFont(UIStyle.BODY_FONT);
        budgetDetailLabel.setForeground(UIStyle.TEXT_DARK);
        budgetCard.add(budTitle);
        budgetCard.add(Box.createVerticalStrut(14));
        budgetCard.add(budgetBar);
        budgetCard.add(Box.createVerticalStrut(10));
        budgetCard.add(budgetDetailLabel);

        summaryRow.add(balanceCard);
        summaryRow.add(budgetCard);
        body.add(summaryRow);
        body.add(Box.createVerticalStrut(20));

        // Action Buttons Card (2x2 large friendly buttons)
        JPanel actionsCard = UIStyle.cardPanel();
        actionsCard.setLayout(new BorderLayout(0, 14));
        JLabel actionsTitle = new JLabel("Everyday Student Banking Actions");
        actionsTitle.setFont(UIStyle.SUBTITLE_FONT);
        actionsTitle.setForeground(UIStyle.NAVY);
        actionsCard.add(actionsTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);
        Dimension bigBtn = new Dimension(300, 72);
        depositBtn.setPreferredSize(bigBtn);
        transferBtn.setPreferredSize(bigBtn);
        loanCenterBtn.setPreferredSize(bigBtn);
        ledgerBtn.setPreferredSize(bigBtn);
        grid.add(depositBtn);
        grid.add(transferBtn);
        grid.add(loanCenterBtn);
        grid.add(ledgerBtn);
        actionsCard.add(grid, BorderLayout.CENTER);

        body.add(actionsCard);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        setMinimumSize(new Dimension(840, 600));
        setSize(960, 680);
        setLocationRelativeTo(null);

        // Wire Button Events
        depositBtn.addActionListener(e -> handleDeposit());
        transferBtn.addActionListener(e -> handlePeerTransfer());
        loanCenterBtn.addActionListener(e -> {
            new LoanCenterFrame(context, currentStudent).setVisible(true);
            dispose();
        });
        ledgerBtn.addActionListener(e -> {
            new LedgerFrame(context, currentStudent).setVisible(true);
            dispose();
        });
        signOutBtn.addActionListener(e -> {
            new LoginFrame(context).setVisible(true);
            dispose();
        });
    }

    public void refreshWallet() {
        new SwingWorker<WalletSummary, Void>() {
            @Override
            protected WalletSummary doInBackground() throws Exception {
                return context.getWalletController().loadWalletSummary(currentStudent.getStudentId());
            }

            @Override
            protected void done() {
                try {
                    WalletSummary summary = get();
                    currentStudent = summary.student();
                    balanceLabel.setText(UIStyle.formatCurrency(currentStudent.getWalletBalance()));

                    BigDecimal budget = currentStudent.getMonthlyBudget();
                    BigDecimal spent = summary.monthlySpent();
                    int percent = 0;
                    if (budget.compareTo(BigDecimal.ZERO) > 0) {
                        percent = spent.multiply(BigDecimal.valueOf(100))
                                .divide(budget, 0, RoundingMode.HALF_UP)
                                .intValue();
                    }
                    budgetBar.setValue(Math.min(percent, 100));
                    budgetBar.setString(percent + "% of monthly budget used");
                    if (percent >= 100) {
                        budgetBar.setForeground(UIStyle.DANGER);
                    } else if (percent >= 75) {
                        budgetBar.setForeground(UIStyle.WARNING);
                    } else {
                        budgetBar.setForeground(UIStyle.TEAL);
                    }
                    budgetDetailLabel.setText(String.format(
                            "Spent this month: %s / %s",
                            UIStyle.formatCurrency(spent),
                            UIStyle.formatCurrency(budget)
                    ));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    JOptionPane.showMessageDialog(
                            DashboardFrame.this,
                            "Unable to refresh wallet: " + ex.getCause().getMessage(),
                            "Refresh Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void handleDeposit() {
        JTextField amountField = new JTextField(14);
        JTextField noteField = new JTextField("Monthly stipend / part-time wages", 20);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Deposit Amount (RWF):"), gbc);
        gbc.gridx = 1; panel.add(amountField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Source / Note:"), gbc);
        gbc.gridx = 1; panel.add(noteField, gbc);

        int res = JOptionPane.showConfirmDialog(
                this, panel, "Quick Deposit", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid RWF amount (e.g., 50000).",
                    "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String note = noteField.getText().trim();
        depositBtn.setEnabled(false);

        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return context.getWalletController().deposit(currentStudent.getStudentId(), amount, note);
            }

            @Override
            protected void done() {
                depositBtn.setEnabled(true);
                try {
                    currentStudent = get();
                    refreshWallet();
                    JOptionPane.showMessageDialog(
                            DashboardFrame.this,
                            "Deposited " + UIStyle.formatCurrency(amount) + " into your campus wallet!",
                            "Deposit Complete",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof BankingException) ? cause.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(DashboardFrame.this, msg, "Deposit Failed", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private void handlePeerTransfer() {
        JTextField recipientField = new JTextField("STU-1002", 16);
        JTextField amountField = new JTextField(16);
        JTextField noteField = new JTextField("Splitting textbook / lab supplies", 20);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Classmate Student ID:"), gbc);
        gbc.gridx = 1; panel.add(recipientField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Amount (RWF):"), gbc);
        gbc.gridx = 1; panel.add(amountField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Memo / Reason:"), gbc);
        gbc.gridx = 1; panel.add(noteField, gbc);

        int res = JOptionPane.showConfirmDialog(
                this, panel, "Campus Peer-to-Peer Transfer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid transfer amount (e.g., 25000).",
                    "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String recipientId = recipientField.getText().trim();
        String note = noteField.getText().trim();
        transferBtn.setEnabled(false);

        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return context.getWalletController().transferToPeer(
                        currentStudent.getStudentId(), recipientId, amount, note
                );
            }

            @Override
            protected void done() {
                transferBtn.setEnabled(true);
                try {
                    currentStudent = get();
                    refreshWallet();
                    JOptionPane.showMessageDialog(
                            DashboardFrame.this,
                            "Sent " + UIStyle.formatCurrency(amount) + " to " + recipientId.toUpperCase() + "!",
                            "Transfer Complete",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof BankingException) ? cause.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(DashboardFrame.this, msg, "Transfer Blocked", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
