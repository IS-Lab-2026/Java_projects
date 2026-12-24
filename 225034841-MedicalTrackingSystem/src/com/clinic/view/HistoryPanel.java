package com.clinic.view;

import com.clinic.controller.HistoryController;
import com.clinic.model.Patient;
import com.clinic.model.Treatment;
import com.clinic.model.User;
import com.clinic.model.Visit;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HistoryPanel extends JPanel {

    private final HistoryController controller;
    private boolean isRefreshing = false;

    private final JComboBox<Patient> cmbPatients = new JComboBox<>();
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnPrint = new JButton("Print / Export PDF Report");
    private final JButton btnFollowUps = new JButton("Upcoming Follow-Ups");
    private final JLabel lblPatientSummary = new JLabel("Select a patient to view full medical history.");

    private final DefaultTableModel visitModel;
    private final JTable visitTable;

    private final DefaultTableModel treatmentModel;
    private final JTable treatmentTable;

    private final JComboBox<String> cmbNewStatus = new JComboBox<>(new String[]{"Ongoing", "Completed", "Follow-Up Required"});
    private final JButton btnUpdateStatus = new JButton("Update Selected Status");

    public HistoryPanel(User currentUser) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] visitCols = {"Visit ID", "Date / Time", "Doctor", "BP", "Temp", "Weight (kg)", "Symptoms", "Diagnosis"};
        visitModel = new DefaultTableModel(visitCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        visitTable = new JTable(visitModel);
        visitTable.setRowHeight(24);

        String[] treatCols = {"Treatment ID", "Visit ID", "Medication / Procedure", "Dosage", "Frequency", "Duration", "Status", "Follow-Up", "Recorded By"};
        treatmentModel = new DefaultTableModel(treatCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        treatmentTable = new JTable(treatmentModel);
        treatmentTable.setRowHeight(24);
        treatmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        initTopBar();
        initCenterTables();
        initBottomControls();
        this.controller = new HistoryController(this, currentUser);
    }

    private void initTopBar() {
        JPanel topWrapper = new JPanel(new BorderLayout(6, 6));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.setBorder(BorderFactory.createTitledBorder("Patient Medical Record Lookup"));

        cmbPatients.setPreferredSize(new Dimension(290, 28));
        btnPrint.setBackground(new Color(15, 82, 130));
        btnPrint.setForeground(Color.WHITE);

        bar.add(new JLabel("Patient:"));
        bar.add(cmbPatients);
        bar.add(btnRefresh);
        bar.add(btnPrint);
        bar.add(btnFollowUps);

        JPanel summaryBar = new JPanel(new BorderLayout());
        summaryBar.setBackground(new Color(235, 243, 250));
        summaryBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        lblPatientSummary.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPatientSummary.setForeground(new Color(15, 82, 130));
        summaryBar.add(lblPatientSummary, BorderLayout.CENTER);

        topWrapper.add(bar, BorderLayout.NORTH);
        topWrapper.add(summaryBar, BorderLayout.SOUTH);
        add(topWrapper, BorderLayout.NORTH);
    }

    private void initCenterTables() {
        JPanel visitPanel = new JPanel(new BorderLayout());
        visitPanel.setBorder(BorderFactory.createTitledBorder("Consultation & Diagnosis History (Newest First)"));
        visitPanel.add(new JScrollPane(visitTable), BorderLayout.CENTER);

        JPanel treatPanel = new JPanel(new BorderLayout());
        treatPanel.setBorder(BorderFactory.createTitledBorder("Treatment & Prescription Timeline"));
        treatPanel.add(new JScrollPane(treatmentTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, visitPanel, treatPanel);
        split.setResizeWeight(0.45);
        add(split, BorderLayout.CENTER);
    }

    private void initBottomControls() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottom.setBorder(BorderFactory.createTitledBorder("Update Treatment Status"));

        btnUpdateStatus.setBackground(new Color(22, 128, 72));
        btnUpdateStatus.setForeground(Color.WHITE);

        bottom.add(new JLabel("New Status:"));
        bottom.add(cmbNewStatus);
        bottom.add(btnUpdateStatus);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refreshPatients() {
        controller.refreshPatients();
    }

    public void populatePatients(List<Patient> patients) {
        isRefreshing = true;
        try {
            Patient prev = (Patient) cmbPatients.getSelectedItem();
            int prevId = (prev != null) ? prev.getPatientId() : -1;
            cmbPatients.removeAllItems();
            for (Patient p : patients) {
                cmbPatients.addItem(p);
                if (p.getPatientId() == prevId) {
                    cmbPatients.setSelectedItem(p);
                }
            }
        } finally {
            isRefreshing = false;
        }
    }

    public void clearHistory(String message) {
        visitModel.setRowCount(0);
        treatmentModel.setRowCount(0);
        lblPatientSummary.setText(message);
    }

    public void displayHistory(String summary, List<Visit> visits, List<Treatment> treatments) {
        int selectedTreatId = getSelectedTreatmentId();

        visitModel.setRowCount(0);
        treatmentModel.setRowCount(0);
        lblPatientSummary.setText(summary);

        for (Visit v : visits) {
            visitModel.addRow(new Object[]{
                v.getVisitId(), v.getVisitDate(), v.getDoctorName(),
                v.getBloodPressure(), v.getTemperature(), v.getWeightKg(),
                v.getSymptoms(), v.getDiagnosis()
            });
        }

        for (Treatment t : treatments) {
            treatmentModel.addRow(new Object[]{
                t.getTreatmentId(), t.getVisitId(), t.getMedicationOrProcedure(),
                t.getDosage(), t.getFrequency(), t.getDuration(),
                t.getStatus(), t.getFollowUpDate() == null ? "-" : t.getFollowUpDate(),
                t.getRecordedByName()
            });
            if (t.getTreatmentId() == selectedTreatId) {
                int lastRow = treatmentModel.getRowCount() - 1;
                treatmentTable.setRowSelectionInterval(lastRow, lastRow);
            }
        }
    }

    public boolean printTextReport(String content) throws PrinterException {
        JTextArea printArea = new JTextArea(content);
        printArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        return printArea.print();
    }

    public void showFollowUpsDialog(String text) {
        JTextArea area = new JTextArea(text, 14, 58);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Upcoming Follow-Ups", JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean isRefreshing() { return isRefreshing; }
    public boolean isDropdownOpen() { return cmbPatients.isPopupVisible(); }
    public Patient getSelectedPatient() { return (Patient) cmbPatients.getSelectedItem(); }
    public String getSelectedNewStatus() { return (String) cmbNewStatus.getSelectedItem(); }

    public int getSelectedTreatmentId() {
        int row = treatmentTable.getSelectedRow();
        if (row == -1) return -1;
        return Integer.parseInt(treatmentModel.getValueAt(row, 0).toString());
    }

    public void setStatusUpdateEnabled(boolean enabled) { btnUpdateStatus.setEnabled(enabled); }
    public void addPatientSelectListener(ActionListener l) { cmbPatients.addActionListener(l); }
    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }
    public void addPrintListener(ActionListener l) { btnPrint.addActionListener(l); }
    public void addFollowUpsListener(ActionListener l) { btnFollowUps.addActionListener(l); }
    public void addUpdateStatusListener(ActionListener l) { btnUpdateStatus.addActionListener(l); }

    public void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}