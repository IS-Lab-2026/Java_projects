package com.mycompany.mudiclinic;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AppointmentPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;

    public AppointmentPanel() {
        appointmentDAO = new AppointmentDAO();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // TOP BAR
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(244, 246, 248));

        JLabel lblTitle = new JLabel("Appointments");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(27, 73, 101));
        topBar.add(lblTitle, BorderLayout.WEST);

        JButton btnBook = new JButton("+ Book Appointment");
        btnBook.setBackground(new Color(14, 124, 123));
        btnBook.setForeground(Color.WHITE);
        btnBook.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBook.setFocusPainted(false);
        topBar.add(btnBook, BorderLayout.EAST);

        // TABLE
        String[] columns = {"ID", "Patient", "Doctor", "Department", "Date", "Time", "Status"};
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

        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadAppointments();
        btnBook.addActionListener(e -> showBookingDialog());
    }

    private void loadAppointments() {
        tableModel.setRowCount(0);
        List<Object[]> list = appointmentDAO.getAllAppointments();
        for (Object[] row : list) {
            tableModel.addRow(row);
        }
    }

    private void showBookingDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Book Appointment", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(9, 2, 10, 10));

        // Load patients
        List<Object[]> patients = patientDAO.getAllPatients();
        JComboBox<String> cbPatient = new JComboBox<>();
        for (Object[] p : patients) {
            cbPatient.addItem(p[0] + " - " + p[1]);
        }

        // Departments
        JComboBox<String> cbDept = new JComboBox<>(new String[]{
            "1 - Malaria & General Care",
            "2 - Eye Care",
            "3 - Child Care",
            "4 - Women & Girls Health"
        });

        JTextField txtReason = new JTextField();
        JTextField txtDate = new JTextField(LocalDate.now().toString());
        JComboBox<String> cbTime = new JComboBox<>();
        JLabel lblDoctor = new JLabel("Suggested doctor will appear here");

        dialog.add(new JLabel(" Patient:")); dialog.add(cbPatient);
        dialog.add(new JLabel(" Department / Illness:")); dialog.add(cbDept);
        dialog.add(new JLabel(" Reason:")); dialog.add(txtReason);
        dialog.add(new JLabel(" Date (YYYY-MM-DD):")); dialog.add(txtDate);
        dialog.add(new JLabel(" Time:")); dialog.add(cbTime);
        dialog.add(new JLabel(" Suggested Doctor:")); dialog.add(lblDoctor);

        JButton btnCheck = new JButton("Load Available Slots");
        JButton btnSave = new JButton("Confirm Appointment");
        btnSave.setBackground(new Color(46, 158, 91));
        btnSave.setForeground(Color.WHITE);

        dialog.add(btnCheck);
        dialog.add(btnSave);

        // Load slots when button clicked
        btnCheck.addActionListener(e -> {
            try {
                int deptId = Integer.parseInt(((String) cbDept.getSelectedItem()).split(" - ")[0]);
                int doctorId = appointmentDAO.suggestDoctorByDepartment(deptId);
                if (doctorId == -1) {
                    JOptionPane.showMessageDialog(dialog, "No doctor for this department.");
                    return;
                }
                lblDoctor.setText("Dr. ID " + doctorId + " (auto-assigned)");

                LocalDate date = LocalDate.parse(txtDate.getText().trim());
                int dayOfWeek = date.getDayOfWeek().getValue(); // 1=Mon ... 7=Sun

                if (!appointmentDAO.isDoctorWorkingOnDay(doctorId, dayOfWeek)) {
                    JOptionPane.showMessageDialog(dialog, "Doctor is NOT working on this day!");
                    return;
                }

                String[] hours = appointmentDAO.getDoctorHours(doctorId, dayOfWeek);
                if (hours == null) return;

                List<String> booked = appointmentDAO.getBookedTimes(doctorId, txtDate.getText().trim());
                cbTime.removeAllItems();

                int startHour = Integer.parseInt(hours[0].substring(0, 2));
                int endHour = Integer.parseInt(hours[1].substring(0, 2));

                for (int h = startHour; h < endHour; h++) {
                    String slot1 = String.format("%02d:00", h);
                    String slot2 = String.format("%02d:30", h);
                    if (!booked.contains(slot1)) cbTime.addItem(slot1);
                    if (!booked.contains(slot2)) cbTime.addItem(slot2);
                }

                if (cbTime.getItemCount() == 0) {
                    JOptionPane.showMessageDialog(dialog, "All slots booked for this day!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD.");
            }
        });

        // Save appointment
        btnSave.addActionListener(e -> {
            try {
                int patientId = Integer.parseInt(((String) cbPatient.getSelectedItem()).split(" - ")[0]);
                int deptId = Integer.parseInt(((String) cbDept.getSelectedItem()).split(" - ")[0]);
                int doctorId = appointmentDAO.suggestDoctorByDepartment(deptId);
                String date = txtDate.getText().trim();
                String time = (String) cbTime.getSelectedItem();
                String reason = txtReason.getText().trim();

                if (time == null) {
                    JOptionPane.showMessageDialog(dialog, "Load available slots and pick a time first.");
                    return;
                }

                String result = appointmentDAO.bookAppointment(patientId, doctorId, deptId, date, time, reason);
                if (result.equals("SUCCESS")) {
                    JOptionPane.showMessageDialog(dialog, "Appointment Booked Successfully!");
                    dialog.dispose();
                    loadAppointments();
                } else if (result.equals("DOUBLE_BOOKING")) {
                    JOptionPane.showMessageDialog(dialog, "DOUBLE BOOKING BLOCKED! That slot is already taken.");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Error: " + result);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields correctly.");
            }
        });

        dialog.setVisible(true);
    }
}