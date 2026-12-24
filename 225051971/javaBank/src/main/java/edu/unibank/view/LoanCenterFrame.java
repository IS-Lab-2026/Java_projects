package edu.unibank.view;

import edu.unibank.controller.AppContext;
import edu.unibank.controller.BankingException;
import edu.unibank.model.Student;
import edu.unibank.model.StudentLoan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Screen 3: Zero-Interest Micro-Loan Center (JFrame).
 * Lets eligible students apply for semester-aligned 0% study loans and repay active loans.
 */
public class LoanCenterFrame extends JFrame {

    private final AppContext context;
    private Student currentStudent;

    private final JComboBox<String> purposeCombo = new JComboBox<>(new String[]{
            "Textbook Advance",
            "Exam Fee Support",
            "Lab Supplies & Equipment",
            "Emergency Meal Allowance"
    });
    private final JTextField amountField = new JTextField("100000", 10);
    private final JComboBox<String> dueDateCombo = new JComboBox<>(new String[]{
            "2027-05-15 (End of Spring)",
            "2027-08-20 (End of Summer)",
            "2027-12-18 (End of Fall)"
    });
    private final JButton applyButton = UIStyle.accentButton("Apply & Disburse (0% Interest)");
    private final JButton repayButton = UIStyle.primaryButton("Repay Selected Loan");
    private final JButton backButton = UIStyle.secondaryButton("Back to Dashboard");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Loan ID", "Purpose", "Amount", "Semester Due Date", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable loanTable = new JTable(tableModel);

    public LoanCenterFrame(AppContext context, Student student) {
        super("UniBank — Zero-Interest Micro-Loan Center");
        this.context = context;
        this.currentStudent = student;
        initUI();
        loadLoans();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_LIGHT);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel("Zero-Interest Student Micro-Loan Center");
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UIStyle.BG_LIGHT);
        body.setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));

        // Policy Banner
        JPanel policy = new JPanel(new BorderLayout());
        policy.setBackground(UIStyle.SOFT_TEAL_BG);
        policy.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, UIStyle.TEAL),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JLabel policyText = new JLabel(
                "<html><b>Student-Friendly Promise:</b> Up to RWF 500,000 per advance • 0% interest • " +
                "Repayment aligned with semester end • Approved automatically if you have no overdue loans.</html>"
        );
        policyText.setFont(UIStyle.BODY_FONT);
        policy.add(policyText, BorderLayout.CENTER);
        policy.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        body.add(policy);
        body.add(Box.createVerticalStrut(14));

        // Application Form Card
        JPanel formCard = UIStyle.cardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        purposeCombo.setEditable(true);
        purposeCombo.setFont(UIStyle.BODY_FONT);
        amountField.setFont(UIStyle.BODY_FONT);
        dueDateCombo.setFont(UIStyle.BODY_FONT);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        JLabel formHeading = new JLabel("Request a Short-Term Study Advance");
        formHeading.setFont(UIStyle.SUBTITLE_FONT);
        formHeading.setForeground(UIStyle.NAVY);
        formCard.add(formHeading, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; formCard.add(new JLabel("Purpose:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; formCard.add(purposeCombo, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Amount (RWF):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; formCard.add(amountField, gbc);

        gbc.gridy = 2; gbc.gridx = 0; gbc.weightx = 0; formCard.add(new JLabel("Semester Due Date:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; formCard.add(dueDateCombo, gbc);
        gbc.gridx = 2; gbc.gridwidth = 2; formCard.add(applyButton, gbc);

        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 185));
        body.add(formCard);
        body.add(Box.createVerticalStrut(14));

        // Loans Table Card
        JPanel tableCard = UIStyle.cardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JLabel tableTitle = new JLabel("Your Micro-Loans (" + currentStudent.getStudentId() + ")");
        tableTitle.setFont(UIStyle.SUBTITLE_FONT);
        tableTitle.setForeground(UIStyle.NAVY);
        tableCard.add(tableTitle, BorderLayout.NORTH);

        loanTable.setFont(UIStyle.BODY_FONT);
        loanTable.setRowHeight(32);
        loanTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        loanTable.getTableHeader().setFont(UIStyle.BOLD_FONT);
        tableCard.add(new JScrollPane(loanTable), BorderLayout.CENTER);

        JPanel footerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerActions.setOpaque(false);
        footerActions.add(repayButton);
        tableCard.add(footerActions, BorderLayout.SOUTH);

        body.add(tableCard);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        setMinimumSize(new Dimension(860, 620));
        setSize(980, 700);
        setLocationRelativeTo(null);

        applyButton.addActionListener(e -> handleApplyLoan());
        repayButton.addActionListener(e -> handleRepayLoan());
        backButton.addActionListener(e -> {
            new DashboardFrame(context, currentStudent).setVisible(true);
            dispose();
        });
    }

    private void loadLoans() {
        new SwingWorker<List<StudentLoan>, Void>() {
            @Override
            protected List<StudentLoan> doInBackground() throws Exception {
                return context.getLoanController().getLoansForStudent(currentStudent.getStudentId());
            }

            @Override
            protected void done() {
                try {
                    List<StudentLoan> loans = get();
                    tableModel.setRowCount(0);
                    for (StudentLoan loan : loans) {
                        tableModel.addRow(new Object[]{
                                loan.getLoanId(),
                                loan.getPurpose(),
                                UIStyle.formatCurrency(loan.getAmount()),
                                loan.getSemesterDueDate(),
                                loan.getStatus()
                        });
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    JOptionPane.showMessageDialog(
                            LoanCenterFrame.this,
                            "Could not load loans: " + ex.getCause().getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void handleApplyLoan() {
        Object selectedPurpose = purposeCombo.getEditor().getItem();
        String purpose = selectedPurpose == null ? "" : selectedPurpose.toString().trim();
        String dueDate = (String) dueDateCombo.getSelectedItem();

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid loan amount (e.g., 100000).",
                    "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return;
        }

        applyButton.setEnabled(false);

        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return context.getLoanController().applyForMicroLoan(
                        currentStudent.getStudentId(), purpose, amount, dueDate
                );
            }

            @Override
            protected void done() {
                applyButton.setEnabled(true);
                try {
                    currentStudent = get();
                    loadLoans();
                    JOptionPane.showMessageDialog(
                            LoanCenterFrame.this,
                            "Approved! " + UIStyle.formatCurrency(amount) + " has been added to your wallet.\n" +
                            "New Wallet Balance: " + UIStyle.formatCurrency(currentStudent.getWalletBalance()),
                            "0% Micro-Loan Disbursed",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof BankingException) ? cause.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(LoanCenterFrame.this, msg, "Loan Request Notice", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private void handleRepayLoan() {
        int row = loanTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an ACTIVE or OVERDUE loan row to repay.",
                    "Select a Loan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int loanId = (int) tableModel.getValueAt(row, 0);
        String purpose = (String) tableModel.getValueAt(row, 1);
        String amountText = (String) tableModel.getValueAt(row, 2);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Repay Loan #" + loanId + " (" + purpose + ") for " + amountText + " from your wallet?",
                "Confirm Loan Repayment",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        repayButton.setEnabled(false);

        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return context.getLoanController().repayLoan(currentStudent.getStudentId(), loanId);
            }

            @Override
            protected void done() {
                repayButton.setEnabled(true);
                try {
                    currentStudent = get();
                    loadLoans();
                    JOptionPane.showMessageDialog(
                            LoanCenterFrame.this,
                            "Loan #" + loanId + " repaid in full! New Wallet Balance: " +
                                    UIStyle.formatCurrency(currentStudent.getWalletBalance()),
                            "Repayment Successful",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof BankingException) ? cause.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(LoanCenterFrame.this, msg, "Repayment Notice", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
