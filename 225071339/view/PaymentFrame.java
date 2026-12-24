
package moviebookingsystem.view;

import moviebookingsystem.dao.PaymentDao;
import moviebookingsystem.model.Payment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class PaymentFrame extends JFrame {

    private JTable paymentTable;

    private JTextField bookingIdField;
    private JTextField amountField;
    private JComboBox<String> methodBox;
    private JComboBox<String> statusBox;

    private JButton paymentButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton backButton;

    private PaymentDao paymentDao = new PaymentDao();
    private DefaultTableModel tableModel;

    public PaymentFrame() {

        setTitle("Payment Management");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // TABLE
        String[] columns = {
            "Payment ID", "Booking ID", "Amount",
            "Payment Method", "Payment Status", "Payment Date"
        };

        tableModel = new DefaultTableModel(columns, 0);
        paymentTable = new JTable(tableModel);

        loadPayments();

        JScrollPane scrollPane = new JScrollPane(paymentTable);

        // INPUT FIELDS
        bookingIdField = new JTextField(12);
        amountField = new JTextField(12);

        methodBox = new JComboBox<>(new String[]{
            "CASH", "MOBILE_MONEY", "CARD"
        });

        statusBox = new JComboBox<>(new String[]{
            "SUCCESS", "PENDING", "FAILED"
        });

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        inputPanel.add(new JLabel("Booking ID:"));
        inputPanel.add(bookingIdField);

        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);

        inputPanel.add(new JLabel("Payment Method:"));
        inputPanel.add(methodBox);

        inputPanel.add(new JLabel("Payment Status:"));
        inputPanel.add(statusBox);

        // BUTTONS
        paymentButton = new JButton("Make Payment");
        updateButton = new JButton("Update Payment");
        deleteButton = new JButton("Delete Payment");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(paymentButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ADD PAYMENT
        paymentButton.addActionListener(e -> savePayment(false));

        // UPDATE PAYMENT
        updateButton.addActionListener(e -> savePayment(true));

        // DELETE PAYMENT
        deleteButton.addActionListener(e -> {

            int row = paymentTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a payment to delete.");
                return;
            }

            int paymentId = (int) tableModel.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this payment?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                if (paymentDao.deletePayment(paymentId)) {
                    JOptionPane.showMessageDialog(this,
                            "Payment deleted successfully!");
                    loadPayments();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete payment.");
                }
            }
        });

        // SELECT PAYMENT
        paymentTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = paymentTable.getSelectedRow();

                if (row != -1) {

                    bookingIdField.setText(
                            tableModel.getValueAt(row, 1).toString());

                    amountField.setText(
                            tableModel.getValueAt(row, 2).toString());

                    methodBox.setSelectedItem(
                            tableModel.getValueAt(row, 3).toString());

                    statusBox.setSelectedItem(
                            tableModel.getValueAt(row, 4).toString());
                }
            }
        });

        // BACK BUTTON
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
    }

    // ADD OR UPDATE PAYMENT
    private void savePayment(boolean update) {

        try {

            int bookingId = Integer.parseInt(
                    bookingIdField.getText().trim());

            BigDecimal amount = new BigDecimal(
                    amountField.getText().trim());

            String method = methodBox.getSelectedItem().toString();

            String status = statusBox.getSelectedItem().toString();

            if (bookingId <= 0 || amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Enter a valid Booking ID and positive amount.");
                return;
            }

            int paymentId = 0;

            if (update) {

                int row = paymentTable.getSelectedRow();

                if (row == -1) {
                    JOptionPane.showMessageDialog(this,
                            "Please select a payment to update.");
                    return;
                }

                paymentId = (int) tableModel.getValueAt(row, 0);
            }

            Payment payment = new Payment(
                    paymentId,
                    bookingId,
                    amount,
                    method,
                    status,
                    null
            );

            boolean success;

            if (update) {
                success = paymentDao.updatePayment(payment);
            } else {
                success = paymentDao.addPayment(payment);
            }

            if (success) {

                JOptionPane.showMessageDialog(this,
                        update ? "Payment updated successfully!"
                               : "Payment recorded successfully!");

                loadPayments();
                clearFields();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Operation failed. Check that the Booking ID exists.");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for Booking ID and amount.");
        }
    }

    // LOAD PAYMENTS
    private void loadPayments() {

        tableModel.setRowCount(0);

        List<Payment> payments = paymentDao.getAllPayments();

        for (Payment payment : payments) {

            Object[] row = {
                payment.getPaymentId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getPaymentDate()
            };

            tableModel.addRow(row);
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        bookingIdField.setText("");
        amountField.setText("");
        methodBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
    }
}
