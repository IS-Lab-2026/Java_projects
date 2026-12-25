package com.mycompany.umutungolandtracker.view;

import com.mycompany.umutungolandtracker.model.Plot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class LandTrackerFrame extends JFrame {

    private final JTextField plotCodeField = new JTextField(10);
    private final JTextField ownerField = new JTextField(14);
    private final JTextField locationField = new JTextField(12);
    private final JTextField areaField = new JTextField(8);
    private final JTextField priceField = new JTextField(10);
    private final JButton addPlotButton = new JButton("Add Plot");

    private final JTextField amountField = new JTextField(10);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> methodCombo = new JComboBox<>(
            new String[]{"CASH", "MTN_MOMO", "AIRTEL_MONEY", "BANK_TRANSFER"}
    );
    private final JTextField receiptField = new JTextField(10);
    private final JButton recordPaymentButton = new JButton("Record Installment");
    private final JButton refreshButton = new JButton("Refresh");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Plot Code", "Owner", "Location", "Area (m²)", "Total", "Paid", "Balance", "Status"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable plotTable = new JTable(tableModel);

    public LandTrackerFrame() {
        setTitle("Umutungo Land Payment & Record Tracker");
        setSize(980, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel plotForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        plotForm.setBorder(BorderFactory.createTitledBorder("Register Plot"));
        plotForm.add(new JLabel("Code:"));
        plotForm.add(plotCodeField);
        plotForm.add(new JLabel("Owner:"));
        plotForm.add(ownerField);
        plotForm.add(new JLabel("Location:"));
        plotForm.add(locationField);
        plotForm.add(new JLabel("Area:"));
        plotForm.add(areaField);
        plotForm.add(new JLabel("Price:"));
        plotForm.add(priceField);
        plotForm.add(addPlotButton);

        JPanel paymentForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paymentForm.setBorder(BorderFactory.createTitledBorder("Installment (Select Row Below)"));
        paymentForm.add(new JLabel("Amount:"));
        paymentForm.add(amountField);
        paymentForm.add(new JLabel("Date:"));
        paymentForm.add(dateField);
        paymentForm.add(new JLabel("Method:"));
        paymentForm.add(methodCombo);
        paymentForm.add(new JLabel("Receipt:"));
        paymentForm.add(receiptField);
        paymentForm.add(recordPaymentButton);
        paymentForm.add(refreshButton);

        topPanel.add(plotForm);
        topPanel.add(paymentForm);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(plotTable), BorderLayout.CENTER);
    }

    public void setPlots(List<Plot> plots) {
        tableModel.setRowCount(0);
        for (Plot p : plots) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getPlotCode(),
                    p.getOwnerName(),
                    p.getLocation(),
                    p.getAreaSqm(),
                    p.getTotalPrice(),
                    p.getAmountPaid(),
                    p.getBalance(),
                    p.getStatus()
            });
        }
    }

    public Integer getSelectedPlotId() {
        int row = plotTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    public String getPlotCodeInput() { return plotCodeField.getText(); }
    public String getOwnerNameInput() { return ownerField.getText(); }
    public String getLocationInput() { return locationField.getText(); }
    public String getAreaInput() { return areaField.getText(); }
    public String getTotalPriceInput() { return priceField.getText(); }
    public JButton getAddPlotButton() { return addPlotButton; }

    public String getInstallmentAmountInput() { return amountField.getText(); }
    public String getPaymentDateInput() { return dateField.getText(); }
    public String getPaymentMethodInput() { return (String) methodCombo.getSelectedItem(); }
    public String getReceiptRefInput() { return receiptField.getText(); }
    public JButton getRecordPaymentButton() { return recordPaymentButton; }
    public JButton getRefreshButton() { return refreshButton; }

    public void clearPlotInputs() {
        plotCodeField.setText("");
        ownerField.setText("");
        locationField.setText("");
        areaField.setText("");
        priceField.setText("");
    }

    public void clearPaymentInputs() {
        amountField.setText("");
        receiptField.setText("");
        dateField.setText(LocalDate.now().toString());
    }
}
