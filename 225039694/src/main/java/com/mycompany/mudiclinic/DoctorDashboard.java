package com.mycompany.mudiclinic;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorDashboard extends JFrame {
    private int doctorId;
    private String doctorName;
    private JTable table;
    private DefaultTableModel tableModel;
    private DoctorConsultationDAO dao;

    public DoctorDashboard(int doctorId, String doctorName) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.dao = new DoctorConsultationDAO();

        setTitle("MUDI CLINIC - Doctor Dashboard (" + doctorName + ")");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- TOP BAR ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(27, 73, 101));
        topBar.setPreferredSize(new Dimension(0, 55));
        JLabel lblWelcome = new JLabel("  Welcome, " + doctorName);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWelcome.setForeground(Color.WHITE);
        topBar.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(214, 69, 69));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.setBackground(new Color(27, 73, 101));
        logoutPanel.add(btnLogout);
        topBar.add(logoutPanel, BorderLayout.EAST);

        // --- MAIN CONTENT ---
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(new Color(244, 246, 248));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("My Assigned Appointments");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(27, 73, 101));
        content.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Appt ID", "Patient", "Date", "Time", "Reason", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(27, 73, 101));
        table.getTableHeader().setForeground(Color.WHITE);
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnConsult = new JButton("Open Consultation & Mark Outcome (YES / NO)");
        btnConsult.setBackground(new Color(14, 124, 123));
        btnConsult.setForeground(Color.WHITE);
        btnConsult.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnConsult.setPreferredSize(new Dimension(0, 45));
        btnConsult.setFocusPainted(false);
        content.add(btnConsult, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        loadAppointments();

        btnConsult.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please click on an appointment row first!", "Select Appointment", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int apptId = (int) tableModel.getValueAt(selectedRow, 0);
            String patientName = (String) tableModel.getValueAt(selectedRow, 1);
            openConsultationDialog(apptId, patientName);
        });
    }

    private void loadAppointments() {
        tableModel.setRowCount(0);
        List<Object[]> list = dao.getMyAppointments(doctorId);
        for (Object[] row : list) {
            tableModel.addRow(row);
        }
    }

    private void openConsultationDialog(int apptId, String patientName) {
        int[] details = dao.getAppointmentDetails(apptId);
        if (details == null) return;
        int patientId = details[0];

        JDialog dialog = new JDialog(this, "Consultation - " + patientName, true);
        dialog.setSize(600, 620);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // --- HISTORY AREA ---
        JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        List<Object[]> history = dao.getPatientHistory(patientId);
        if (history.isEmpty()) {
            historyArea.setText("No previous medical records for this patient.\n");
        } else {
            StringBuilder sb = new StringBuilder("Previous Visits:\n\n");
            for (Object[] h : history) {
                sb.append("• ").append(h[0]).append(" — ")
                  .append(h[1]).append(" — ").append(h[2])
                  .append(" [").append(h[3]).append("]\n");
            }
            historyArea.setText(sb.toString());
        }
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setPreferredSize(new Dimension(550, 130));
        historyScroll.setBorder(BorderFactory.createTitledBorder("Patient Medical History"));

        // --- FORM AREA ---
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField txtDiagnosis = new JTextField();
        JTextField txtTreatment = new JTextField();
        JTextField txtNotes = new JTextField();
        
        // Clear YES/NO outcome choices
        JComboBox<String> cbOutcome = new JComboBox<>(new String[]{
            "TREATED (YES)",
            "REFERRED (NO - Specialist)",
            "NO_SHOW (NO - Absent)",
            "FOLLOW_UP (NO - Book Again)"
        });

        formPanel.add(new JLabel(" Diagnosis:")); formPanel.add(txtDiagnosis);
        formPanel.add(new JLabel(" Treatment:")); formPanel.add(txtTreatment);
        formPanel.add(new JLabel(" Notes:")); formPanel.add(txtNotes);
        formPanel.add(new JLabel(" Treatment Result (YES/NO):")); formPanel.add(cbOutcome);

        JButton btnSave = new JButton("Save Record & Submit Outcome");
        btnSave.setBackground(new Color(46, 158, 91));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setFocusPainted(false);
        formPanel.add(new JLabel(""));
        formPanel.add(btnSave);

        btnSave.addActionListener(e -> {
            String diagnosis = txtDiagnosis.getText().trim();
            String treatment = txtTreatment.getText().trim();
            String notes = txtNotes.getText().trim();
            
            // Extract pure outcome string from combo
            String selected = (String) cbOutcome.getSelectedItem();
            String outcome = selected.split(" ")[0]; // gets TREATED, REFERRED, NO_SHOW, or FOLLOW_UP

            if (diagnosis.isEmpty() || treatment.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Diagnosis and Treatment are required!", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (dao.saveConsultation(patientId, doctorId, apptId, diagnosis, treatment, notes, outcome)) {
                JOptionPane.showMessageDialog(dialog, "Consultation Saved!\nOutcome marked as: " + outcome);
                dialog.dispose();
                loadAppointments();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error: This appointment already has a consultation record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(historyScroll, BorderLayout.NORTH);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}