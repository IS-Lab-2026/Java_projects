package com.clinic.view;

import com.clinic.controller.VisitTreatmentController;
import com.clinic.model.Patient;
import com.clinic.model.ServiceItem;
import com.clinic.model.User;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;

public class VisitTreatmentPanel extends JPanel {

    private final VisitTreatmentController controller;
    private boolean refreshingLists = false;

    private final JComboBox<Patient> cmbPatients = new JComboBox<>();
    private final JComboBox<User> cmbDoctors = new JComboBox<>();
    private final JButton btnRefresh = new JButton("Refresh Lists");
    private final JLabel lblAlertBanner = new JLabel("Select a patient to view medical alerts (Allergies & Blood Group).");
    private final JLabel lblBillingStatus = new JLabel("Billing: --");

    private final JTextField txtBP = new JTextField(12);
    private final JTextField txtTemp = new JTextField(12);
    private final JTextField txtWeight = new JTextField(12);
    private final JComboBox<ServiceItem> cmbConsultCatalog = new JComboBox<>();
    private final JTextField txtConsultationFee = new JTextField("0.00", 12);
    private final JTextArea txtSymptoms = new JTextArea(4, 20);
    private final JTextArea txtDiagnosis = new JTextArea(4, 20);

    private final JComboBox<ServiceItem> cmbTreatmentCatalog = new JComboBox<>();
    private final JTextField txtMedication = new JTextField(18);
    private final JTextField txtDosage = new JTextField(18);
    private final JTextField txtFrequency = new JTextField(18);
    private final JTextField txtDuration = new JTextField(18);
    private final JTextField txtTreatmentCost = new JTextField("0.00", 18);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Ongoing", "Completed", "Follow-Up Required"});
    private final JTextField txtFollowUpDate = new JTextField(18);
    private final JTextArea txtInstructions = new JTextArea(4, 20);

    private final JButton btnSave = new JButton("Save Visit & Treatment");
    private final JButton btnClear = new JButton("Clear Form");
    private final JLabel lblReadOnlyNote = new JLabel("Read-only: Only Doctors or Admins can record diagnoses and prescriptions.");

    public VisitTreatmentPanel(User currentUser) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        initTopSelection();
        initCenterForms();
        initBottomButtons();
        this.controller = new VisitTreatmentController(this, currentUser);
    }

    private void initTopSelection() {
        JPanel topWrapper = new JPanel(new BorderLayout(8, 8));

        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        selectPanel.setBorder(BorderFactory.createTitledBorder("Patient & Attending Doctor"));

        cmbPatients.setPreferredSize(new Dimension(280, 28));
        cmbDoctors.setPreferredSize(new Dimension(240, 28));

        selectPanel.add(new JLabel("Patient:"));
        selectPanel.add(cmbPatients);
        selectPanel.add(new JLabel("Doctor:"));
        selectPanel.add(cmbDoctors);
        selectPanel.add(btnRefresh);

        JPanel alertPanel = new JPanel(new BorderLayout(15, 0));
        alertPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        alertPanel.setBackground(new Color(255, 243, 205));
        lblAlertBanner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAlertBanner.setForeground(new Color(133, 100, 4));
        lblBillingStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBillingStatus.setForeground(new Color(90, 90, 90));
        alertPanel.add(lblAlertBanner, BorderLayout.CENTER);
        alertPanel.add(lblBillingStatus, BorderLayout.EAST);

        topWrapper.add(selectPanel, BorderLayout.NORTH);
        topWrapper.add(alertPanel, BorderLayout.SOUTH);
        add(topWrapper, BorderLayout.NORTH);
    }

    private void initCenterForms() {
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 14, 0));

        JPanel visitPanel = new JPanel(new GridBagLayout());
        visitPanel.setBorder(BorderFactory.createTitledBorder("1. Consultation, Vitals & Diagnosis"));
        GridBagConstraints gbc = createGbc();

        int r = 0;
        addRow(visitPanel, gbc, r++, "Blood Pressure (e.g. 120/80):", txtBP);
        addRow(visitPanel, gbc, r++, "Temperature (e.g. 36.8 C):", txtTemp);
        addRow(visitPanel, gbc, r++, "Weight in kg (e.g. 68.5):", txtWeight);
        addRow(visitPanel, gbc, r++, "Consultation Type:", cmbConsultCatalog);
        addRow(visitPanel, gbc, r++, "Consultation Fee:", txtConsultationFee);

        txtSymptoms.setLineWrap(true);
        txtSymptoms.setWrapStyleWord(true);
        addAreaRow(visitPanel, gbc, r++, "Symptoms / Complaints *:", txtSymptoms);

        txtDiagnosis.setLineWrap(true);
        txtDiagnosis.setWrapStyleWord(true);
        addAreaRow(visitPanel, gbc, r, "Clinical Diagnosis *:", txtDiagnosis);

        JPanel treatPanel = new JPanel(new GridBagLayout());
        treatPanel.setBorder(BorderFactory.createTitledBorder("2. Treatment & Prescription Plan"));
        GridBagConstraints gbc2 = createGbc();

        int t = 0;
        addRow(treatPanel, gbc2, t++, "Quick Select (Price List):", cmbTreatmentCatalog);
        addRow(treatPanel, gbc2, t++, "Medication / Procedure *:", txtMedication);
        addRow(treatPanel, gbc2, t++, "Dosage (e.g. 500 mg):", txtDosage);
        addRow(treatPanel, gbc2, t++, "Frequency (e.g. 2x daily):", txtFrequency);
        addRow(treatPanel, gbc2, t++, "Duration (e.g. 7 days):", txtDuration);
        addRow(treatPanel, gbc2, t++, "Treatment Price / Cost:", txtTreatmentCost);
        addRow(treatPanel, gbc2, t++, "Status:", cmbStatus);

        txtFollowUpDate.setToolTipText("Optional format: YYYY-MM-DD");
        addRow(treatPanel, gbc2, t++, "Follow-Up Date (YYYY-MM-DD):", txtFollowUpDate);

        txtInstructions.setLineWrap(true);
        txtInstructions.setWrapStyleWord(true);
        addAreaRow(treatPanel, gbc2, t, "Special Instructions:", txtInstructions);

        splitPanel.add(visitPanel);
        splitPanel.add(treatPanel);
        add(splitPanel, BorderLayout.CENTER);
    }

    private void initBottomButtons() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));

        btnSave.setBackground(new Color(22, 128, 72));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(200, 36));

        lblReadOnlyNote.setForeground(new Color(180, 45, 45));
        lblReadOnlyNote.setVisible(false);

        bottom.add(lblReadOnlyNote);
        bottom.add(btnClear);
        bottom.add(btnSave);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refreshData() {
        controller.refreshData();
    }

    public void populateDropdowns(List<Patient> patients, List<User> doctors, int currentUserId) {
        refreshingLists = true;
        try {
            Patient selectedP = (Patient) cmbPatients.getSelectedItem();
            int prevPId = (selectedP != null) ? selectedP.getPatientId() : -1;
            cmbPatients.removeAllItems();
            for (Patient p : patients) {
                cmbPatients.addItem(p);
                if (p.getPatientId() == prevPId) {
                    cmbPatients.setSelectedItem(p);
                }
            }

            User selectedD = (User) cmbDoctors.getSelectedItem();
            int prevDId = (selectedD != null) ? selectedD.getUserId() : currentUserId;
            cmbDoctors.removeAllItems();
            for (User d : doctors) {
                cmbDoctors.addItem(d);
                if (d.getUserId() == prevDId) {
                    cmbDoctors.setSelectedItem(d);
                }
            }
        } finally {
            refreshingLists = false;
        }
    }

    public void populateServiceCatalogs(List<ServiceItem> items) {
        refreshingLists = true;
        try {
            ServiceItem prevConsult = (ServiceItem) cmbConsultCatalog.getSelectedItem();
            int prevCId = (prevConsult != null) ? prevConsult.getServiceId() : 0;

            ServiceItem prevTreat = (ServiceItem) cmbTreatmentCatalog.getSelectedItem();
            int prevTId = (prevTreat != null) ? prevTreat.getServiceId() : 0;

            cmbConsultCatalog.removeAllItems();
            cmbConsultCatalog.addItem(new ServiceItem(0, "-- Custom Consultation Fee --", "Consultation", 0.0));

            cmbTreatmentCatalog.removeAllItems();
            cmbTreatmentCatalog.addItem(new ServiceItem(0, "-- Select from Price List (Optional) --", "Other", 0.0));

            for (ServiceItem item : items) {
                if ("Consultation".equalsIgnoreCase(item.getCategory())) {
                    cmbConsultCatalog.addItem(item);
                    if (item.getServiceId() == prevCId) {
                        cmbConsultCatalog.setSelectedItem(item);
                    }
                } else {
                    cmbTreatmentCatalog.addItem(item);
                    if (item.getServiceId() == prevTId) {
                        cmbTreatmentCatalog.setSelectedItem(item);
                    }
                }
            }
        } finally {
            refreshingLists = false;
        }
    }

    public void clearForm() {
        refreshingLists = true;
        try {
            txtBP.setText("");
            txtTemp.setText("");
            txtWeight.setText("");
            if (cmbConsultCatalog.getItemCount() > 0) cmbConsultCatalog.setSelectedIndex(0);
            txtConsultationFee.setText("0.00");
            txtSymptoms.setText("");
            txtDiagnosis.setText("");
            if (cmbTreatmentCatalog.getItemCount() > 0) cmbTreatmentCatalog.setSelectedIndex(0);
            txtMedication.setText("");
            txtDosage.setText("");
            txtFrequency.setText("");
            txtDuration.setText("");
            txtTreatmentCost.setText("0.00");
            cmbStatus.setSelectedIndex(0);
            txtFollowUpDate.setText("");
            txtInstructions.setText("");
        } finally {
            refreshingLists = false;
        }
    }

    public boolean isRefreshingLists() { return refreshingLists; }
    public boolean isDropdownOpen() {
        return cmbPatients.isPopupVisible()
                || cmbDoctors.isPopupVisible()
                || cmbConsultCatalog.isPopupVisible()
                || cmbTreatmentCatalog.isPopupVisible();
    }
    public Patient getSelectedPatient() { return (Patient) cmbPatients.getSelectedItem(); }
    public User getSelectedDoctor() { return (User) cmbDoctors.getSelectedItem(); }
    public ServiceItem getSelectedConsultCatalog() { return (ServiceItem) cmbConsultCatalog.getSelectedItem(); }
    public ServiceItem getSelectedTreatmentCatalog() { return (ServiceItem) cmbTreatmentCatalog.getSelectedItem(); }
    public String getBloodPressure() { return txtBP.getText().trim(); }
    public String getTemperature() { return txtTemp.getText().trim(); }
    public String getWeightText() { return txtWeight.getText().trim(); }
    public String getConsultationFeeText() { return txtConsultationFee.getText().trim(); }
    public String getSymptoms() { return txtSymptoms.getText().trim(); }
    public String getDiagnosis() { return txtDiagnosis.getText().trim(); }
    public String getMedication() { return txtMedication.getText().trim(); }
    public String getDosage() { return txtDosage.getText().trim(); }
    public String getFrequency() { return txtFrequency.getText().trim(); }
    public String getDuration() { return txtDuration.getText().trim(); }
    public String getTreatmentCostText() { return txtTreatmentCost.getText().trim(); }
    public String getStatus() { return (String) cmbStatus.getSelectedItem(); }
    public String getFollowUpDateText() { return txtFollowUpDate.getText().trim(); }
    public String getInstructions() { return txtInstructions.getText().trim(); }

    public void setConsultationFeeText(String text) { txtConsultationFee.setText(text); }
    public void setMedicationText(String text) { txtMedication.setText(text); }
    public void setTreatmentCostText(String text) { txtTreatmentCost.setText(text); }

    public void setAlertText(String text) { lblAlertBanner.setText(text); }
    public void setBillingStatus(String text, Color color) {
        lblBillingStatus.setText(text);
        lblBillingStatus.setForeground(color);
    }

    public void setPrescribeAllowed(boolean allowed) {
        btnSave.setEnabled(allowed);
        lblReadOnlyNote.setVisible(!allowed);
    }

    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }
    public void addPatientSelectListener(ActionListener l) { cmbPatients.addActionListener(l); }
    public void addConsultCatalogListener(ActionListener l) { cmbConsultCatalog.addActionListener(l); }
    public void addTreatmentCatalogListener(ActionListener l) { cmbTreatmentCatalog.addActionListener(l); }
    public void addSaveListener(ActionListener l) { btnSave.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }

    public void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg); }
    public void showWarning(String msg) { JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    private GridBagConstraints createGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        return gbc;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(comp, gbc);
    }

    private void addAreaRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextArea area) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(new JScrollPane(area), gbc);
    }
}