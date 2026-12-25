package com.clinic.view;

import com.clinic.controller.BillingController;
import com.clinic.model.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class BillingPanel extends JPanel {

    private BillingController controller;

    // Left panel - Bill & Payment fields
    private JTextField txtBillCode;
    private JTextField txtPatientInfo;
    private JTextField txtVisitDate;
    private JLabel lblStatusBadge;
    private JTextField txtConsultationFee;
    private JTextField txtTreatmentTotal;
    private JComboBox<String> cmbInsurancePlan;
    private JTextField txtDiscount;
    private JTextField txtTotalAmount;
    private JTextField txtAmountPaid;
    private JTextField txtBalanceDue;
    private JComboBox<String> cmbPaymentMethod;
    private JTextField txtNotes;

    private JButton btnRecordPayment;
    private JButton btnPayFull;
    private JButton btnPrintReceipt;
    private JButton btnClear;

    // Right panel - Search, Bills table, Visit Treatments table
    private JTextField txtSearch;
    private JComboBox<String> cmbStatusFilter;
    private JButton btnSearch;
    private JButton btnShowAll;
    private JButton btnSyncBills;
    private JButton btnPriceCatalog;

    private JTable tblBills;
    private DefaultTableModel billsTableModel;

    private JTable tblVisitTreatments;
    private DefaultTableModel treatmentsTableModel;
    private JTextField txtTreatmentCost;
    private JButton btnUpdateTreatmentCost;

    // Bottom summary & reports bar
    private JButton btnRevenueReport;
    private JButton btnExportCsv;
    private JLabel lblTodayCollected;
    private JLabel lblTotalPending;

    public BillingPanel() {
        initComponents();
    }

    public BillingPanel(User currentUser) {
        initComponents();
        this.controller = new BillingController(this, currentUser);
    }

    public void refreshData() {
        if (controller != null) {
            controller.syncAndRefresh();
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ================= LEFT PANEL (Billing Form) =================
        JPanel formContainer = new JPanel(new BorderLayout(5, 10));
        formContainer.setBorder(new TitledBorder("Bill & Payment Details"));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBorder(new EmptyBorder(8, 10, 8, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtBillCode = createReadOnlyField();
        txtPatientInfo = createReadOnlyField();
        txtVisitDate = createReadOnlyField();

        lblStatusBadge = new JLabel("NO BILL SELECTED");
        lblStatusBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatusBadge.setForeground(new Color(100, 100, 100));

        txtConsultationFee = new JTextField("0.00");
        txtTreatmentTotal = createReadOnlyField();
        txtTreatmentTotal.setText("0.00");

        cmbInsurancePlan = new JComboBox<>(new String[]{
            "None (0%)",
            "Mutuelle de Santé (90%)",
            "RSSB / RAMA (85%)",
            "MMI (85%)",
            "Private Insurance (80%)",
            "100% Covered (100%)",
            "Custom"
        });

        txtDiscount = new JTextField("0.00");

        txtTotalAmount = createReadOnlyField();
        txtTotalAmount.setFont(new Font("SansSerif", Font.BOLD, 13));
        txtTotalAmount.setText("0.00");

        txtAmountPaid = new JTextField("0.00");

        txtBalanceDue = createReadOnlyField();
        txtBalanceDue.setFont(new Font("SansSerif", Font.BOLD, 13));
        txtBalanceDue.setForeground(new Color(180, 40, 40));
        txtBalanceDue.setText("0.00");

        cmbPaymentMethod = new JComboBox<>(new String[]{
            "Cash", "Mobile Money", "Card", "Insurance", "Unpaid"
        });
        txtNotes = new JTextField();

        int row = 0;
        addFormRow(fieldsPanel, gbc, row++, "Bill Code:", txtBillCode);
        addFormRow(fieldsPanel, gbc, row++, "Patient:", txtPatientInfo);
        addFormRow(fieldsPanel, gbc, row++, "Visit Date:", txtVisitDate);
        addFormRow(fieldsPanel, gbc, row++, "Payment Status:", lblStatusBadge);
        addFormRow(fieldsPanel, gbc, row++, "Consultation Fee:", txtConsultationFee);
        addFormRow(fieldsPanel, gbc, row++, "Treatments Total:", txtTreatmentTotal);
        addFormRow(fieldsPanel, gbc, row++, "Insurance Plan:", cmbInsurancePlan);
        addFormRow(fieldsPanel, gbc, row++, "Insurance / Discount:", txtDiscount);
        addFormRow(fieldsPanel, gbc, row++, "Patient Payable:", txtTotalAmount);
        addFormRow(fieldsPanel, gbc, row++, "Amount Paid:", txtAmountPaid);
        addFormRow(fieldsPanel, gbc, row++, "Balance Due:", txtBalanceDue);
        addFormRow(fieldsPanel, gbc, row++, "Payment Method:", cmbPaymentMethod);
        addFormRow(fieldsPanel, gbc, row++, "Notes:", txtNotes);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBorder(new EmptyBorder(5, 10, 10, 10));

        btnRecordPayment = new JButton("Record Payment");
        btnRecordPayment.setBackground(new Color(40, 167, 69));
        btnRecordPayment.setForeground(Color.WHITE);
        btnRecordPayment.setFocusPainted(false);

        btnPayFull = new JButton("Fill Full Balance");
        btnPayFull.setBackground(new Color(0, 123, 255));
        btnPayFull.setForeground(Color.WHITE);
        btnPayFull.setFocusPainted(false);

        btnPrintReceipt = new JButton("Print Receipt");
        btnClear = new JButton("Clear");

        btnPanel.add(btnRecordPayment);
        btnPanel.add(btnPayFull);
        btnPanel.add(btnPrintReceipt);
        btnPanel.add(btnClear);

        formContainer.add(fieldsPanel, BorderLayout.NORTH);
        formContainer.add(btnPanel, BorderLayout.SOUTH);

        JScrollPane leftScroll = new JScrollPane(formContainer);
        leftScroll.setPreferredSize(new Dimension(380, 0));
        leftScroll.setBorder(null);

        // ================= RIGHT PANEL (Bills & Treatment Charges) =================
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(new TitledBorder("Patient Bills & Charges"));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));
        topBar.add(new JLabel("Search:"));
        txtSearch = new JTextField(14);
        topBar.add(txtSearch);

        topBar.add(new JLabel("Status:"));
        cmbStatusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "PARTIAL", "PAID"});
        topBar.add(cmbStatusFilter);

        btnSearch = new JButton("Search");
        btnShowAll = new JButton("Show All");
        btnSyncBills = new JButton("Sync Visits");
        btnPriceCatalog = new JButton("Price Catalog");
        btnPriceCatalog.setBackground(new Color(15, 82, 130));
        btnPriceCatalog.setForeground(Color.WHITE);
        btnPriceCatalog.setFocusPainted(false);

        topBar.add(btnSearch);
        topBar.add(btnShowAll);
        topBar.add(btnSyncBills);
        topBar.add(btnPriceCatalog);

        String[] billCols = {
            "Bill ID", "Bill Code", "Patient Code", "Patient Name",
            "Visit Date", "Consult Fee", "Treatments", "Covered/Disc",
            "Patient Due", "Paid", "Balance", "Status", "Method"
        };
        billsTableModel = new DefaultTableModel(billCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblBills = new JTable(billsTableModel);
        tblBills.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBills.setRowHeight(24);
        tblBills.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] colWidths = {55, 85, 90, 140, 120, 85, 85, 90, 85, 85, 85, 75, 95};
        for (int i = 0; i < colWidths.length; i++) {
            tblBills.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        JScrollPane billsScroll = new JScrollPane(tblBills);

        JPanel treatmentsPanel = new JPanel(new BorderLayout(5, 5));
        treatmentsPanel.setBorder(new TitledBorder("Treatments & Procedures for Selected Bill"));

        String[] treatCols = {
            "ID", "Medication / Procedure", "Dosage", "Duration", "Status", "Cost"
        };
        treatmentsTableModel = new DefaultTableModel(treatCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblVisitTreatments = new JTable(treatmentsTableModel);
        tblVisitTreatments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblVisitTreatments.setRowHeight(22);

        JScrollPane treatScroll = new JScrollPane(tblVisitTreatments);

        JPanel treatCostBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        treatCostBar.add(new JLabel("Selected Treatment Cost:"));
        txtTreatmentCost = new JTextField(10);
        btnUpdateTreatmentCost = new JButton("Update Treatment Price");
        treatCostBar.add(txtTreatmentCost);
        treatCostBar.add(btnUpdateTreatmentCost);

        treatmentsPanel.add(treatScroll, BorderLayout.CENTER);
        treatmentsPanel.add(treatCostBar, BorderLayout.SOUTH);

        JSplitPane splitTables = new JSplitPane(JSplitPane.VERTICAL_SPLIT, billsScroll, treatmentsPanel);
        splitTables.setResizeWeight(0.62);

        // Bottom Reports & Summary Bar
        JPanel summaryBar = new JPanel(new BorderLayout(10, 4));

        JPanel reportBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRevenueReport = new JButton("Revenue Report");
        btnRevenueReport.setBackground(new Color(15, 82, 130));
        btnRevenueReport.setForeground(Color.WHITE);
        btnRevenueReport.setFocusPainted(false);

        btnExportCsv = new JButton("Export CSV (Excel)");
        reportBtns.add(btnRevenueReport);
        reportBtns.add(btnExportCsv);

        JPanel totalsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 6));
        lblTodayCollected = new JLabel("Today's Collected: 0.00");
        lblTodayCollected.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTodayCollected.setForeground(new Color(30, 130, 60));

        lblTotalPending = new JLabel("Total Pending Balance: 0.00");
        lblTotalPending.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalPending.setForeground(new Color(180, 50, 40));

        totalsPanel.add(lblTodayCollected);
        totalsPanel.add(lblTotalPending);

        summaryBar.add(reportBtns, BorderLayout.WEST);
        summaryBar.add(totalsPanel, BorderLayout.EAST);

        rightPanel.add(topBar, BorderLayout.NORTH);
        rightPanel.add(splitTables, BorderLayout.CENTER);
        rightPanel.add(summaryBar, BorderLayout.SOUTH);

        add(leftScroll, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JTextField createReadOnlyField() {
        JTextField tf = new JTextField();
        tf.setEditable(false);
        tf.setBackground(new Color(235, 238, 242));
        return tf;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    // ================= GETTERS FOR CONTROLLER =================
    public JTextField getTxtBillCode() { return txtBillCode; }
    public JTextField getTxtPatientInfo() { return txtPatientInfo; }
    public JTextField getTxtVisitDate() { return txtVisitDate; }
    public JLabel getLblStatusBadge() { return lblStatusBadge; }
    public JTextField getTxtConsultationFee() { return txtConsultationFee; }
    public JTextField getTxtTreatmentTotal() { return txtTreatmentTotal; }
    public JComboBox<String> getCmbInsurancePlan() { return cmbInsurancePlan; }
    public JTextField getTxtDiscount() { return txtDiscount; }
    public JTextField getTxtTotalAmount() { return txtTotalAmount; }
    public JTextField getTxtAmountPaid() { return txtAmountPaid; }
    public JTextField getTxtBalanceDue() { return txtBalanceDue; }
    public JComboBox<String> getCmbPaymentMethod() { return cmbPaymentMethod; }
    public JTextField getTxtNotes() { return txtNotes; }

    public JButton getBtnRecordPayment() { return btnRecordPayment; }
    public JButton getBtnPayFull() { return btnPayFull; }
    public JButton getBtnPrintReceipt() { return btnPrintReceipt; }
    public JButton getBtnClear() { return btnClear; }

    public JTextField getTxtSearch() { return txtSearch; }
    public JComboBox<String> getCmbStatusFilter() { return cmbStatusFilter; }
    public JButton getBtnSearch() { return btnSearch; }
    public JButton getBtnShowAll() { return btnShowAll; }
    public JButton getBtnSyncBills() { return btnSyncBills; }
    public JButton getBtnPriceCatalog() { return btnPriceCatalog; }

    public JTable getTblBills() { return tblBills; }
    public DefaultTableModel getBillsTableModel() { return billsTableModel; }

    public JTable getTblVisitTreatments() { return tblVisitTreatments; }
    public DefaultTableModel getTreatmentsTableModel() { return treatmentsTableModel; }
    public JTextField getTxtTreatmentCost() { return txtTreatmentCost; }
    public JButton getBtnUpdateTreatmentCost() { return btnUpdateTreatmentCost; }

    public JButton getBtnRevenueReport() { return btnRevenueReport; }
    public JButton getBtnExportCsv() { return btnExportCsv; }
    public JLabel getLblTodayCollected() { return lblTodayCollected; }
    public JLabel getLblTotalPending() { return lblTotalPending; }
}