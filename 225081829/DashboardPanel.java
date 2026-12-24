package com.mycompany.bizztrack;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class DashboardPanel extends JPanel {

    private final JTextArea reportArea = new JTextArea();

    public DashboardPanel(Runnable onLogout) {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("BIZTRACK MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(new Color(0, 102, 153));
        add(title, BorderLayout.NORTH);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", createProductPanel());
        tabs.addTab("Employees", createEmployeePanel());
        tabs.addTab("Sales", createSalesPanel());
        tabs.addTab("Report", new JScrollPane(reportArea));

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() instanceof JScrollPane) {
                refreshReport();
            }
        });

        add(tabs, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.RED);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> onLogout.run());
        add(logoutButton, BorderLayout.SOUTH);

        refreshReport();
    }

    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JTextField productNameField = new JTextField();
        JTextField quantityField = new JTextField();
        JButton addProductButton = new JButton("Add Product");

        panel.add(new JLabel("Product Name:"));
        panel.add(productNameField);

        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);

        panel.add(new JLabel(""));
        panel.add(addProductButton);

        addProductButton.addActionListener(e -> {
            String name = productNameField.getText().trim();
            try {
                int stock = Integer.parseInt(quantityField.getText().trim());
                if (name.isEmpty() || stock < 0) {
                    JOptionPane.showMessageDialog(this, "Enter valid product details.");
                    return;
                }

                DatabaseManager.addProduct(name, stock);
                refreshReport();

                productNameField.setText("");
                quantityField.setText("");
                JOptionPane.showMessageDialog(this, "Product Added Successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity must be a whole number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        JTextField employeeNameField = new JTextField();
        JButton addEmployeeButton = new JButton("Register Employee");

        panel.add(new JLabel("Employee Name:"));
        panel.add(employeeNameField);

        panel.add(new JLabel(""));
        panel.add(addEmployeeButton);

        addEmployeeButton.addActionListener(e -> {
            String name = employeeNameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter employee name.");
                return;
            }

            try {
                DatabaseManager.addEmployee(name);
                refreshReport();

                employeeNameField.setText("");
                JOptionPane.showMessageDialog(this, "Employee Registered Successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createSalesPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        JTextField saleAmountField = new JTextField();
        JButton recordSaleButton = new JButton("Record Sale");

        panel.add(new JLabel("Sale Amount (RWF):"));
        panel.add(saleAmountField);

        panel.add(new JLabel(""));
        panel.add(recordSaleButton);

        recordSaleButton.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(saleAmountField.getText().trim());
                if (!Double.isFinite(amount) || amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter a valid positive amount.");
                    return;
                }

                DatabaseManager.recordSale(amount);
                refreshReport();

                saleAmountField.setText("");
                JOptionPane.showMessageDialog(this, "Sale Recorded Successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid sale amount.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        return panel;
    }

    public final void refreshReport() {
        try {
            reportArea.setText(DatabaseManager.buildReport());
        } catch (SQLException ex) {
            reportArea.setText("Failed to load report: " + ex.getMessage());
        }
    }
}