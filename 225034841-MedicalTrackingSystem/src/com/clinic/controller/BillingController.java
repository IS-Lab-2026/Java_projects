package com.clinic.controller;

import com.clinic.dao.AuditDAO;
import com.clinic.dao.BillDAO;
import com.clinic.dao.ServiceCatalogDAO;
import com.clinic.dao.TreatmentDAO;
import com.clinic.model.Bill;
import com.clinic.model.ServiceItem;
import com.clinic.model.Treatment;
import com.clinic.model.User;
import com.clinic.view.BillingPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class BillingController {

    private final BillingPanel view;
    private final User currentUser;
    private final BillDAO billDAO = new BillDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final ServiceCatalogDAO catalogDAO = new ServiceCatalogDAO();

    private Bill selectedBill;
    private boolean updatingInsurance = false;

    public BillingController(BillingPanel view, User currentUser) {
        this.view = view;
        this.currentUser = currentUser;
        initController();
        billDAO.syncMissingBillsForVisits(0.0);
        refreshBills();
    }

    private void initController() {
        view.getBtnSearch().addActionListener(e -> refreshBills());
        view.getCmbStatusFilter().addActionListener(e -> refreshBills());
        view.getBtnShowAll().addActionListener(e -> {
            view.getTxtSearch().setText("");
            view.getCmbStatusFilter().setSelectedItem("ALL");
            refreshBills();
        });
        view.getBtnSyncBills().addActionListener(e -> {
            billDAO.syncMissingBillsForVisits(0.0);
            refreshBills();
            JOptionPane.showMessageDialog(view, "Visits synchronized with billing!");
        });
        view.getBtnPriceCatalog().addActionListener(e -> openPriceCatalogDialog());
        view.getBtnClear().addActionListener(e -> clearForm());

        view.getBtnPayFull().addActionListener(e -> fillFullBalance());
        view.getBtnRecordPayment().addActionListener(e -> recordPayment());
        view.getBtnPrintReceipt().addActionListener(e -> printReceipt());
        view.getBtnUpdateTreatmentCost().addActionListener(e -> updateSelectedTreatmentCost());
        view.getBtnRevenueReport().addActionListener(e -> showRevenueReportDialog());
        view.getBtnExportCsv().addActionListener(e -> exportBillsToCsv());

        view.getCmbInsurancePlan().addActionListener(e -> {
            if (!updatingInsurance) {
                applySelectedInsurancePlan();
            }
        });

        view.getTblBills().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBill();
            }
        });

        view.getTblVisitTreatments().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = view.getTblVisitTreatments().getSelectedRow();
                if (row >= 0) {
                    Object costVal = view.getTreatmentsTableModel().getValueAt(row, 5);
                    view.getTxtTreatmentCost().setText(costVal != null ? costVal.toString() : "0.00");
                }
            }
        });

        view.getTxtConsultationFee().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (!"Custom".equals(view.getCmbInsurancePlan().getSelectedItem())) {
                    applySelectedInsurancePlan();
                } else {
                    recalculatePreview();
                }
            }
        });

        view.getTxtDiscount().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updatingInsurance = true;
                view.getCmbInsurancePlan().setSelectedItem("Custom");
                updatingInsurance = false;
                recalculatePreview();
            }
        });

        view.getTxtAmountPaid().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                recalculatePreview();
            }
        });
    }

    public void syncAndRefresh() {
        billDAO.syncMissingBillsForVisits(0.0);
        refreshBills();
    }

    public void refreshBills() {
        String status = (String) view.getCmbStatusFilter().getSelectedItem();
        String keyword = view.getTxtSearch().getText();
        List<Bill> bills = billDAO.getBills(status, keyword);

        DefaultTableModel model = view.getBillsTableModel();
        model.setRowCount(0);

        for (Bill b : bills) {
            model.addRow(new Object[]{
                b.getBillId(),
                b.getBillCode(),
                b.getPatientCode(),
                b.getPatientName(),
                b.getVisitDate(),
                String.format("%.2f", b.getConsultationFee()),
                String.format("%.2f", b.getTreatmentTotal()),
                String.format("%.2f", b.getDiscount()),
                String.format("%.2f", b.getTotalAmount()),
                String.format("%.2f", b.getAmountPaid()),
                String.format("%.2f", b.getBalanceDue()),
                b.getPaymentStatus(),
                b.getPaymentMethod()
            });
        }
        refreshSummary();
    }

    private void refreshSummary() {
        double today = billDAO.getTodayCollectedTotal();
        double pending = billDAO.getTotalPendingBalance();
        view.getLblTodayCollected().setText(String.format("Today's Collected: %,.2f", today));
        view.getLblTotalPending().setText(String.format("Total Pending Balance: %,.2f", pending));
    }

    private void loadSelectedBill() {
        int row = view.getTblBills().getSelectedRow();
        if (row < 0) {
            return;
        }
        int billId = Integer.parseInt(view.getBillsTableModel().getValueAt(row, 0).toString());
        selectedBill = billDAO.getBillById(billId);
        if (selectedBill == null) {
            return;
        }

        view.getTxtBillCode().setText(selectedBill.getBillCode());
        view.getTxtPatientInfo().setText(selectedBill.getPatientCode() + " - " + selectedBill.getPatientName());
        view.getTxtVisitDate().setText(selectedBill.getVisitDate());
        updateStatusBadge(selectedBill.getPaymentStatus());

        view.getTxtConsultationFee().setText(String.format("%.2f", selectedBill.getConsultationFee()));
        view.getTxtTreatmentTotal().setText(String.format("%.2f", selectedBill.getTreatmentTotal()));

        updatingInsurance = true;
        String notes = selectedBill.getNotes() != null ? selectedBill.getNotes() : "";
        if (selectedBill.getDiscount() == 0.0) {
            view.getCmbInsurancePlan().setSelectedItem("None (0%)");
        } else if (notes.contains("Mutuelle")) {
            view.getCmbInsurancePlan().setSelectedItem("Mutuelle de Santé (90%)");
        } else if (notes.contains("RSSB")) {
            view.getCmbInsurancePlan().setSelectedItem("RSSB / RAMA (85%)");
        } else if (notes.contains("MMI")) {
            view.getCmbInsurancePlan().setSelectedItem("MMI (85%)");
        } else if (notes.contains("Private Insurance")) {
            view.getCmbInsurancePlan().setSelectedItem("Private Insurance (80%)");
        } else if (notes.contains("100% Covered")) {
            view.getCmbInsurancePlan().setSelectedItem("100% Covered (100%)");
        } else {
            view.getCmbInsurancePlan().setSelectedItem("Custom");
        }
        updatingInsurance = false;

        view.getTxtDiscount().setText(String.format("%.2f", selectedBill.getDiscount()));
        view.getTxtTotalAmount().setText(String.format("%.2f", selectedBill.getTotalAmount()));
        view.getTxtAmountPaid().setText(String.format("%.2f", selectedBill.getAmountPaid()));
        view.getTxtBalanceDue().setText(String.format("%.2f", selectedBill.getBalanceDue()));
        view.getCmbPaymentMethod().setSelectedItem(selectedBill.getPaymentMethod());
        view.getTxtNotes().setText(notes);

        loadVisitTreatments(selectedBill.getVisitId());
    }

    private void loadVisitTreatments(int visitId) {
        DefaultTableModel model = view.getTreatmentsTableModel();
        model.setRowCount(0);
        view.getTxtTreatmentCost().setText("");

        List<Treatment> list = treatmentDAO.getTreatmentsByVisit(visitId);
        for (Treatment t : list) {
            model.addRow(new Object[]{
                t.getTreatmentId(),
                t.getMedicationOrProcedure(),
                t.getDosage(),
                t.getDuration(),
                t.getStatus(),
                String.format("%.2f", t.getCost())
            });
        }
    }

    private void updateSelectedTreatmentCost() {
        if (selectedBill == null) {
            JOptionPane.showMessageDialog(view, "Please select a patient bill first.");
            return;
        }
        int row = view.getTblVisitTreatments().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Please select a treatment row in the lower table.");
            return;
        }
        double newCost;
        try {
            newCost = Double.parseDouble(view.getTxtTreatmentCost().getText().trim());
            if (newCost < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Enter a valid non-negative price.");
            return;
        }

        int treatmentId = Integer.parseInt(view.getTreatmentsTableModel().getValueAt(row, 0).toString());
        if (treatmentDAO.updateTreatmentCost(treatmentId, newCost)) {
            billDAO.refreshTreatmentTotal(selectedBill.getVisitId());
            int currentBillId = selectedBill.getBillId();
            refreshBills();
            reselectBillRow(currentBillId);
            JOptionPane.showMessageDialog(view, "Treatment price updated!");
        }
    }

    private void openPriceCatalogDialog() {
        Window owner = SwingUtilities.getWindowAncestor(view);
        JDialog dialog = new JDialog(owner, "Service & Medication Price Catalog", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(780, 480);
        dialog.setLocationRelativeTo(view);
        dialog.setLayout(new BorderLayout(10, 10));

        DefaultTableModel catModel = new DefaultTableModel(
            new String[]{"ID", "Service / Medication Name", "Category", "Unit Price"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblCat = new JTable(catModel);
        tblCat.setRowHeight(24);
        tblCat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        Runnable reloadCatalog = () -> {
            catModel.setRowCount(0);
            for (ServiceItem s : catalogDAO.getAllServices()) {
                catModel.addRow(new Object[]{
                    s.getServiceId(), s.getServiceName(), s.getCategory(), String.format("%.2f", s.getUnitPrice())
                });
            }
        };
        reloadCatalog.run();

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(18);
        JComboBox<String> cmbCat = new JComboBox<>(new String[]{"Consultation", "Medication", "Lab Test", "Procedure", "Other"});
        JTextField txtPrice = new JTextField("0.00", 12);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Service / Med Name:"), gbc);
        gbc.gridx = 1; formPanel.add(txtName, gbc);
        gbc.gridx = 2; formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 3; formPanel.add(cmbCat, gbc);
        gbc.gridx = 4; formPanel.add(new JLabel("Unit Price:"), gbc);
        gbc.gridx = 5; formPanel.add(txtPrice, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnAdd = new JButton("Add Item");
        btnAdd.setBackground(new Color(40, 167, 69));
        btnAdd.setForeground(Color.WHITE);
        JButton btnUpd = new JButton("Update Selected");
        btnUpd.setBackground(new Color(15, 82, 130));
        btnUpd.setForeground(Color.WHITE);
        JButton btnDel = new JButton("Delete Selected");
        btnDel.setBackground(new Color(180, 45, 45));
        btnDel.setForeground(Color.WHITE);
        JButton btnApply = new JButton("Apply Price to Selected Treatment");
        JButton btnClose = new JButton("Close");

        btnBar.add(btnAdd);
        btnBar.add(btnUpd);
        btnBar.add(btnDel);
        btnBar.add(btnApply);
        btnBar.add(btnClose);

        tblCat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = tblCat.getSelectedRow();
                if (r >= 0) {
                    txtName.setText(catModel.getValueAt(r, 1).toString());
                    cmbCat.setSelectedItem(catModel.getValueAt(r, 2).toString());
                    txtPrice.setText(catModel.getValueAt(r, 3).toString());
                }
            }
        });

        btnAdd.addActionListener(e -> {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Enter a service or medication name.");
                return;
            }
            try {
                double price = Double.parseDouble(txtPrice.getText().trim());
                if (price < 0) throw new NumberFormatException();
                ServiceItem item = new ServiceItem(0, name, (String) cmbCat.getSelectedItem(), price);
                if (catalogDAO.addService(item)) {
                    if (currentUser != null) AuditDAO.log(currentUser.getUserId(), "ADDED_CATALOG_ITEM", name);
                    txtName.setText("");
                    txtPrice.setText("0.00");
                    reloadCatalog.run();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Could not add item (name may already exist).");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Enter a valid non-negative price.");
            }
        });

        btnUpd.addActionListener(e -> {
            int r = tblCat.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(dialog, "Select an item from the catalog table first.");
                return;
            }
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name cannot be empty.");
                return;
            }
            try {
                int id = Integer.parseInt(catModel.getValueAt(r, 0).toString());
                double price = Double.parseDouble(txtPrice.getText().trim());
                if (price < 0) throw new NumberFormatException();
                if (catalogDAO.updateService(id, name, (String) cmbCat.getSelectedItem(), price)) {
                    if (currentUser != null) AuditDAO.log(currentUser.getUserId(), "UPDATED_CATALOG_ITEM", name);
                    reloadCatalog.run();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Enter a valid non-negative price.");
            }
        });

        btnDel.addActionListener(e -> {
            int r = tblCat.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(dialog, "Select an item to delete.");
                return;
            }
            int id = Integer.parseInt(catModel.getValueAt(r, 0).toString());
            String name = catModel.getValueAt(r, 1).toString();
            if (JOptionPane.showConfirmDialog(dialog, "Delete '" + name + "' from catalog?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (catalogDAO.deleteService(id)) {
                    if (currentUser != null) AuditDAO.log(currentUser.getUserId(), "DELETED_CATALOG_ITEM", name);
                    txtName.setText("");
                    txtPrice.setText("0.00");
                    reloadCatalog.run();
                }
            }
        });

        btnApply.addActionListener(e -> {
            int r = tblCat.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(dialog, "Select an item in the catalog first.");
                return;
            }
            if (selectedBill == null || view.getTblVisitTreatments().getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(dialog, "First select a Bill and a Treatment row in the main screen.");
                return;
            }
            view.getTxtTreatmentCost().setText(catModel.getValueAt(r, 3).toString());
            dialog.dispose();
            updateSelectedTreatmentCost();
        });

        btnClose.addActionListener(e -> dialog.dispose());

        dialog.add(formPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(tblCat), BorderLayout.CENTER);
        dialog.add(btnBar, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void applySelectedInsurancePlan() {
        String plan = (String) view.getCmbInsurancePlan().getSelectedItem();
        if (plan == null || "Custom".equals(plan)) {
            return;
        }

        double rate = 0.0;
        if (plan.contains("90%")) {
            rate = 0.90;
        } else if (plan.contains("85%")) {
            rate = 0.85;
        } else if (plan.contains("80%")) {
            rate = 0.80;
        } else if (plan.contains("100%")) {
            rate = 1.00;
        }

        try {
            double consult = parseDoubleSafe(view.getTxtConsultationFee().getText());
            double treat = parseDoubleSafe(view.getTxtTreatmentTotal().getText());
            double gross = consult + treat;
            double covered = gross * rate;

            view.getTxtDiscount().setText(String.format("%.2f", covered));

            if (rate > 0) {
                String currentNotes = view.getTxtNotes().getText().trim();
                if (currentNotes.isEmpty() || currentNotes.startsWith("Insurance:")) {
                    view.getTxtNotes().setText("Insurance: " + plan);
                }
                if (rate == 1.00) {
                    view.getTxtAmountPaid().setText("0.00");
                    view.getCmbPaymentMethod().setSelectedItem("Insurance");
                }
            } else if (view.getTxtNotes().getText().trim().startsWith("Insurance:")) {
                view.getTxtNotes().setText("");
            }

            recalculatePreview();
        } catch (NumberFormatException ignored) {
        }
    }

    private void recalculatePreview() {
        try {
            double consult = parseDoubleSafe(view.getTxtConsultationFee().getText());
            double treat = parseDoubleSafe(view.getTxtTreatmentTotal().getText());
            double discount = parseDoubleSafe(view.getTxtDiscount().getText());
            double paid = parseDoubleSafe(view.getTxtAmountPaid().getText());

            double total = Math.max(0.0, (consult + treat) - discount);
            double balance = Math.max(0.0, total - paid);

            view.getTxtTotalAmount().setText(String.format("%.2f", total));
            view.getTxtBalanceDue().setText(String.format("%.2f", balance));
        } catch (NumberFormatException ignored) {
        }
    }

    private void fillFullBalance() {
        if (selectedBill == null) {
            JOptionPane.showMessageDialog(view, "Please select a bill first.");
            return;
        }
        double consult = parseDoubleSafe(view.getTxtConsultationFee().getText());
        double treat = parseDoubleSafe(view.getTxtTreatmentTotal().getText());
        double discount = parseDoubleSafe(view.getTxtDiscount().getText());
        double total = Math.max(0.0, (consult + treat) - discount);

        view.getTxtTotalAmount().setText(String.format("%.2f", total));
        view.getTxtAmountPaid().setText(String.format("%.2f", total));
        view.getTxtBalanceDue().setText("0.00");

        if (total == 0.0 && discount > 0) {
            view.getCmbPaymentMethod().setSelectedItem("Insurance");
        } else if ("Unpaid".equals(view.getCmbPaymentMethod().getSelectedItem())) {
            view.getCmbPaymentMethod().setSelectedItem("Cash");
        }
    }

    private void recordPayment() {
        if (selectedBill == null) {
            JOptionPane.showMessageDialog(view, "Please select a bill from the table first.");
            return;
        }

        double consult, discount, paid;
        try {
            consult = Double.parseDouble(view.getTxtConsultationFee().getText().trim());
            discount = Double.parseDouble(view.getTxtDiscount().getText().trim());
            paid = Double.parseDouble(view.getTxtAmountPaid().getText().trim());
            if (consult < 0 || discount < 0 || paid < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Please enter valid non-negative numbers for fees and payment.");
            return;
        }

        String method = (String) view.getCmbPaymentMethod().getSelectedItem();
        if ((paid > 0 || discount > 0) && "Unpaid".equals(method)) {
            if (paid == 0 && (consult + parseDoubleSafe(view.getTxtTreatmentTotal().getText()) - discount) <= 0) {
                method = "Insurance";
                view.getCmbPaymentMethod().setSelectedItem("Insurance");
            } else if (paid > 0) {
                JOptionPane.showMessageDialog(view, "Please choose a Payment Method (Cash, Mobile Money, Card, or Insurance).");
                return;
            }
        }

        selectedBill.setConsultationFee(consult);
        selectedBill.setTreatmentTotal(parseDoubleSafe(view.getTxtTreatmentTotal().getText()));
        selectedBill.setDiscount(discount);
        selectedBill.setAmountPaid(paid);
        selectedBill.setPaymentMethod(method);
        selectedBill.setNotes(view.getTxtNotes().getText().trim());
        selectedBill.setBilledBy(currentUser != null ? currentUser.getUserId() : 0);

        if (billDAO.savePayment(selectedBill)) {
            if (currentUser != null) {
                AuditDAO.log(currentUser.getUserId(), "RECORDED_PAYMENT",
                        selectedBill.getBillCode() + " [" + selectedBill.getPaymentStatus() + "]");
            }
            int currentBillId = selectedBill.getBillId();
            refreshBills();
            reselectBillRow(currentBillId);
            JOptionPane.showMessageDialog(view, "Payment saved! Status: " + selectedBill.getPaymentStatus());
        } else {
            JOptionPane.showMessageDialog(view, "Failed to save payment.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRevenueReportDialog() {
        LocalDate today = LocalDate.now();
        JComboBox<String> cmbRange = new JComboBox<>(new String[]{"Today", "This Month", "All Time", "Custom Dates"});
        JTextField txtFrom = new JTextField(today.toString(), 12);
        JTextField txtTo = new JTextField(today.toString(), 12);

        cmbRange.addActionListener(e -> {
            String sel = (String) cmbRange.getSelectedItem();
            if ("Today".equals(sel)) {
                txtFrom.setText(today.toString());
                txtTo.setText(today.toString());
            } else if ("This Month".equals(sel)) {
                txtFrom.setText(today.withDayOfMonth(1).toString());
                txtTo.setText(today.toString());
            } else if ("All Time".equals(sel)) {
                txtFrom.setText("2000-01-01");
                txtTo.setText(today.plusDays(1).toString());
            }
        });

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Preset Range:"));
        panel.add(cmbRange);
        panel.add(new JLabel("From (YYYY-MM-DD):"));
        panel.add(txtFrom);
        panel.add(new JLabel("To (YYYY-MM-DD):"));
        panel.add(txtTo);

        int ok = JOptionPane.showConfirmDialog(view, panel, "Generate Revenue Report", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }

        String fromDate = txtFrom.getText().trim();
        String toDate = txtTo.getText().trim();
        try {
            LocalDate.parse(fromDate);
            LocalDate.parse(toDate);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Invalid date format. Please use YYYY-MM-DD.");
            return;
        }

        String report = billDAO.buildFinancialReport(fromDate, toDate);
        JTextArea area = new JTextArea(report);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);

        int printChoice = JOptionPane.showConfirmDialog(
            view,
            new JScrollPane(area),
            "Financial Revenue Report (Click OK to Print)",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        if (printChoice == JOptionPane.OK_OPTION) {
            try {
                area.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(view, "Printing error: " + ex.getMessage());
            }
        }
    }

    private void exportBillsToCsv() {
        DefaultTableModel model = view.getBillsTableModel();
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(view, "No bills in the table to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Bills to CSV (Excel)");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("Clinic_Bills_" + LocalDate.now() + ".csv"));

        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (int c = 0; c < model.getColumnCount(); c++) {
                pw.print(escapeCsv(model.getColumnName(c)));
                if (c < model.getColumnCount() - 1) pw.print(",");
            }
            pw.println();

            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object val = model.getValueAt(r, c);
                    pw.print(escapeCsv(val != null ? val.toString() : ""));
                    if (c < model.getColumnCount() - 1) pw.print(",");
                }
                pw.println();
            }

            if (currentUser != null) {
                AuditDAO.log(currentUser.getUserId(), "EXPORTED_BILLS_CSV", file.getName());
            }
            JOptionPane.showMessageDialog(view, "Exported " + model.getRowCount() + " bills successfully to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(view, "Failed to export CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeCsv(String val) {
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }

    private void printReceipt() {
        if (selectedBill == null) {
            JOptionPane.showMessageDialog(view, "Please select a bill to print its receipt.");
            return;
        }

        List<Treatment> treatments = treatmentDAO.getTreatmentsByVisit(selectedBill.getVisitId());
        double grossSubtotal = selectedBill.getConsultationFee() + selectedBill.getTreatmentTotal();

        StringBuilder sb = new StringBuilder();
        sb.append("==============================================\n");
        sb.append("     MEDICAL TRACKING & TREATMENT SYSTEM      \n");
        sb.append("               PAYMENT RECEIPT                \n");
        sb.append("==============================================\n");
        sb.append("Receipt / Bill : ").append(selectedBill.getBillCode()).append("\n");
        sb.append("Printed Date   : ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())).append("\n");
        sb.append("Patient        : ").append(selectedBill.getPatientCode()).append(" - ").append(selectedBill.getPatientName()).append("\n");
        sb.append("Visit Date     : ").append(selectedBill.getVisitDate()).append("\n");
        sb.append("----------------------------------------------\n");
        sb.append(String.format("%-28s %15s\n", "Item / Service", "Amount"));
        sb.append("----------------------------------------------\n");
        sb.append(String.format("%-28s %15.2f\n", "Consultation Fee", selectedBill.getConsultationFee()));

        for (Treatment t : treatments) {
            String name = t.getMedicationOrProcedure();
            if (name.length() > 27) {
                name = name.substring(0, 24) + "...";
            }
            sb.append(String.format("%-28s %15.2f\n", name, t.getCost()));
        }

        sb.append("----------------------------------------------\n");
        sb.append(String.format("%-28s %15.2f\n", "Gross Subtotal", grossSubtotal));
        sb.append(String.format("%-28s %15.2f\n", "Insurance / Discount", selectedBill.getDiscount()));
        sb.append(String.format("%-28s %15.2f\n", "PATIENT PAYABLE", selectedBill.getTotalAmount()));
        sb.append(String.format("%-28s %15.2f\n", "AMOUNT PAID", selectedBill.getAmountPaid()));
        sb.append(String.format("%-28s %15.2f\n", "BALANCE DUE", selectedBill.getBalanceDue()));
        sb.append("----------------------------------------------\n");
        sb.append("Payment Method : ").append(selectedBill.getPaymentMethod()).append("\n");
        sb.append("Payment Status : ").append(selectedBill.getPaymentStatus()).append("\n");
        if (selectedBill.getNotes() != null && !selectedBill.getNotes().isEmpty()) {
            sb.append("Notes          : ").append(selectedBill.getNotes()).append("\n");
        }
        sb.append("Cashier/Acct   : ").append(currentUser != null ? currentUser.getFullName() : "").append("\n");
        sb.append("==============================================\n");
        sb.append("         Thank you & get well soon!           \n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);

        int choice = JOptionPane.showConfirmDialog(
            view,
            new JScrollPane(area),
            "Receipt Preview - " + selectedBill.getBillCode(),
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            try {
                area.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(view, "Printing error: " + ex.getMessage());
            }
        }
    }

    private void reselectBillRow(int billId) {
        DefaultTableModel model = view.getBillsTableModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Integer.parseInt(model.getValueAt(i, 0).toString()) == billId) {
                view.getTblBills().setRowSelectionInterval(i, i);
                loadSelectedBill();
                break;
            }
        }
    }

    private void clearForm() {
        selectedBill = null;
        view.getTblBills().clearSelection();
        view.getTxtBillCode().setText("");
        view.getTxtPatientInfo().setText("");
        view.getTxtVisitDate().setText("");
        updateStatusBadge("NO BILL SELECTED");
        view.getTxtConsultationFee().setText("0.00");
        view.getTxtTreatmentTotal().setText("0.00");
        updatingInsurance = true;
        view.getCmbInsurancePlan().setSelectedItem("None (0%)");
        updatingInsurance = false;
        view.getTxtDiscount().setText("0.00");
        view.getTxtTotalAmount().setText("0.00");
        view.getTxtAmountPaid().setText("0.00");
        view.getTxtBalanceDue().setText("0.00");
        view.getCmbPaymentMethod().setSelectedItem("Unpaid");
        view.getTxtNotes().setText("");
        view.getTreatmentsTableModel().setRowCount(0);
        view.getTxtTreatmentCost().setText("");
    }

    private void updateStatusBadge(String status) {
        JLabel badge = view.getLblStatusBadge();
        badge.setText(status);
        switch (status) {
            case "PAID":
                badge.setForeground(new Color(30, 140, 60));
                break;
            case "PARTIAL":
                badge.setForeground(new Color(200, 120, 0));
                break;
            case "PENDING":
                badge.setForeground(new Color(190, 40, 40));
                break;
            default:
                badge.setForeground(new Color(100, 100, 100));
                break;
        }
    }

    private double parseDoubleSafe(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(text.trim());
    }
}