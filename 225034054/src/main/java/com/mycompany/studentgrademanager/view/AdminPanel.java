package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.controller.PasswordUtil;
import com.mycompany.studentgrademanager.dao.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminPanel extends JPanel {

    public AdminPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));

        tabs.addTab("Overview", createOverviewTab());
        tabs.addTab("Manage Students", createStudentTab());
        tabs.addTab("Manage Lecturers", createLecturerTab());
        tabs.addTab("Manage Modules", createModuleTab());
        tabs.addTab("Manage Enrollments", createEnrollmentTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 250, 252));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        statsPanel.setBackground(new Color(248, 250, 252));

        try (Connection conn = DBConnection.getConnection()) {
            statsPanel.add(createStatCard("Total Students", getCount(conn, "students"), new Color(52, 168, 120)));
            statsPanel.add(createStatCard("Total Lecturers", getCount(conn, "lecturers"), new Color(30, 64, 175)));
            statsPanel.add(createStatCard("Active Modules", getCount(conn, "modules"), new Color(217, 155, 56)));
        } catch (Exception e) { e.printStackTrace(); }

        panel.add(statsPanel, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createStatCard(String title, int count, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitle.setForeground(new Color(100, 116, 139));
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));

        JLabel lblCount = new JLabel(String.valueOf(count));
        lblCount.setFont(new Font("SansSerif", Font.BOLD, 48));
        lblCount.setForeground(color);
        lblCount.setAlignmentX(CENTER_ALIGNMENT);

        card.add(lblTitle);
        card.add(lblCount);
        return card;
    }

    private int getCount(Connection conn, String table) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { return 0; }
        return 0;
    }

    private JPanel createStudentTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Reg No", "Full Name"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        loadStudents(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        JPanel addPanel = new JPanel();
        addPanel.add(new JLabel("Reg No:"));
        JTextField txtReg = new JTextField(8); addPanel.add(txtReg);
        addPanel.add(new JLabel("Full Name:"));
        JTextField txtName = new JTextField(10); addPanel.add(txtName);
        JButton btnAddStu = new JButton("Add Student");
        btnAddStu.setBackground(new Color(52, 168, 120)); btnAddStu.setForeground(Color.WHITE);
        addPanel.add(btnAddStu);

        JPanel actionPanel = new JPanel();
        JButton btnDelete = new JButton("Delete Student");
        btnDelete.setBackground(new Color(220, 53, 69)); btnDelete.setForeground(Color.WHITE);
        actionPanel.add(btnDelete);

        bottomPanel.add(addPanel);
        bottomPanel.add(actionPanel);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnAddStu.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection()) {
                String hashed = PasswordUtil.hashPassword("stud123");
                int userId = -1;
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'STUDENT')", Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, txtReg.getText().trim()); stmt.setString(2, hashed); stmt.executeUpdate();
                    ResultSet rs = stmt.getGeneratedKeys(); if (rs.next()) userId = rs.getInt(1);
                }
                if (userId != -1) {
                    try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO students (reg_no, full_name, user_id) VALUES (?, ?, ?)")) {
                        stmt.setString(1, txtReg.getText().trim()); stmt.setString(2, txtName.getText().trim()); stmt.setInt(3, userId); 
                        stmt.executeUpdate();
                    }
                }
                JOptionPane.showMessageDialog(this, "Student Added! (Password: stud123)");
                txtReg.setText(""); txtName.setText("");
                model.setRowCount(0); loadStudents(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String regNo = (String) model.getValueAt(row, 0);
            try (Connection conn = DBConnection.getConnection()) {
                conn.prepareStatement("DELETE FROM marks WHERE reg_no = '" + regNo + "'").executeUpdate();
                conn.prepareStatement("DELETE FROM enrollments WHERE reg_no = '" + regNo + "'").executeUpdate();
                conn.prepareStatement("DELETE FROM students WHERE reg_no = '" + regNo + "'").executeUpdate();
                conn.prepareStatement("DELETE FROM users WHERE username = '" + regNo + "'").executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Deleted.");
                model.setRowCount(0); loadStudents(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        return panel;
    }

    private void loadStudents(DefaultTableModel model) {
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT reg_no, full_name FROM students").executeQuery()) {
            while (rs.next()) { model.addRow(new Object[]{rs.getString(1), rs.getString(2)}); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private JPanel createLecturerTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Full Name", "Username"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        loadLecturers(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        JPanel addPanel = new JPanel();
        addPanel.add(new JLabel("Username:"));
        JTextField txtUser = new JTextField(8); addPanel.add(txtUser);
        addPanel.add(new JLabel("Name:"));
        JTextField txtName = new JTextField(10); addPanel.add(txtName);
        addPanel.add(new JLabel("Pass:"));
        JTextField txtPass = new JTextField(8); addPanel.add(txtPass);
        JButton btnAdd = new JButton("Add Lecturer");
        btnAdd.setBackground(new Color(52, 168, 120)); btnAdd.setForeground(Color.WHITE);
        addPanel.add(btnAdd);

        JPanel delPanel = new JPanel();
        JButton btnDeleteLec = new JButton("Delete Selected Lecturer");
        btnDeleteLec.setBackground(new Color(220, 53, 69)); btnDeleteLec.setForeground(Color.WHITE);
        delPanel.add(btnDeleteLec);

        bottomPanel.add(addPanel);
        bottomPanel.add(delPanel);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection()) {
                String hashed = PasswordUtil.hashPassword(txtPass.getText().trim());
                int userId = -1;
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'LECTURER')", Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, txtUser.getText().trim()); stmt.setString(2, hashed); stmt.executeUpdate();
                    ResultSet rs = stmt.getGeneratedKeys(); if (rs.next()) userId = rs.getInt(1);
                }
                if (userId != -1) {
                    try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO lecturers (full_name, user_id) VALUES (?, ?)")) {
                        stmt.setString(1, txtName.getText().trim()); stmt.setInt(2, userId); stmt.executeUpdate();
                    }
                }
                JOptionPane.showMessageDialog(this, "Lecturer Added!");
                txtUser.setText(""); txtName.setText(""); txtPass.setText("");
                model.setRowCount(0); loadLecturers(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnDeleteLec.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int lecId = (int) model.getValueAt(row, 0);
            try (Connection conn = DBConnection.getConnection()) {
                try (PreparedStatement check = conn.prepareStatement("SELECT COUNT(*) FROM modules WHERE lecturer_id = ?")) {
                    check.setInt(1, lecId); ResultSet rs = check.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) { JOptionPane.showMessageDialog(this, "Cannot delete: Lecturer is assigned to modules!"); return; }
                }
                int userId = -1;
                try (PreparedStatement get = conn.prepareStatement("SELECT user_id FROM lecturers WHERE lecturer_id = ?")) {
                    get.setInt(1, lecId); ResultSet rs = get.executeQuery(); if (rs.next()) userId = rs.getInt(1);
                }
                conn.prepareStatement("DELETE FROM lecturers WHERE lecturer_id = " + lecId).executeUpdate();
                if (userId != -1) conn.prepareStatement("DELETE FROM users WHERE user_id = " + userId).executeUpdate();
                JOptionPane.showMessageDialog(this, "Lecturer Deleted.");
                model.setRowCount(0); loadLecturers(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        return panel;
    }

    private void loadLecturers(DefaultTableModel model) {
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT l.lecturer_id, l.full_name, u.username FROM lecturers l JOIN users u ON l.user_id = u.user_id").executeQuery()) {
            while (rs.next()) { model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)}); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private JPanel createModuleTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Module Code", "Module Name", "Assigned Lecturer"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        loadModules(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        JPanel addPanel = new JPanel();
        addPanel.add(new JLabel("Code:"));
        JTextField txtCode = new JTextField(5); addPanel.add(txtCode);
        addPanel.add(new JLabel("Name:"));
        JTextField txtModName = new JTextField(10); addPanel.add(txtModName);
        addPanel.add(new JLabel("Lecturer:"));
        JComboBox<String> comboLecturers = new JComboBox<>();
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT lecturer_id, full_name FROM lecturers").executeQuery()) {
            while (rs.next()) comboLecturers.addItem(rs.getInt(1) + "|" + rs.getString(2));
        } catch (Exception ex) {}
        addPanel.add(comboLecturers);

        JButton btnAdd = new JButton("Create Module");
        btnAdd.setBackground(new Color(52, 168, 120)); btnAdd.setForeground(Color.WHITE);
        addPanel.add(btnAdd);

        JPanel delPanel = new JPanel();
        JButton btnDeleteMod = new JButton("Delete Selected Module");
        btnDeleteMod.setBackground(new Color(220, 53, 69)); btnDeleteMod.setForeground(Color.WHITE);
        delPanel.add(btnDeleteMod);

        bottomPanel.add(addPanel);
        bottomPanel.add(delPanel);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            if (comboLecturers.getSelectedItem() == null) return;
            int lecId = Integer.parseInt(comboLecturers.getSelectedItem().toString().split("\\|")[0]);
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO modules (module_code, module_name, lecturer_id) VALUES (?, ?, ?)")) {
                stmt.setString(1, txtCode.getText().trim().toUpperCase()); stmt.setString(2, txtModName.getText().trim()); stmt.setInt(3, lecId);
                stmt.executeUpdate(); JOptionPane.showMessageDialog(this, "Module Created & Assigned!");
                txtCode.setText(""); txtModName.setText(""); model.setRowCount(0); loadModules(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnDeleteMod.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String modCode = (String) model.getValueAt(row, 0);
            try (Connection conn = DBConnection.getConnection()) {
                conn.prepareStatement("DELETE FROM marks WHERE module_code = '" + modCode + "'").executeUpdate();
                conn.prepareStatement("DELETE FROM enrollments WHERE module_code = '" + modCode + "'").executeUpdate();
                conn.prepareStatement("DELETE FROM modules WHERE module_code = '" + modCode + "'").executeUpdate();
                JOptionPane.showMessageDialog(this, "Module Deleted.");
                model.setRowCount(0); loadModules(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        return panel;
    }

    private void loadModules(DefaultTableModel model) {
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT m.module_code, m.module_name, l.full_name FROM modules m LEFT JOIN lecturers l ON m.lecturer_id = l.lecturer_id").executeQuery()) {
            while (rs.next()) { model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3)}); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private JPanel createEnrollmentTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Student Reg No", "Module Code"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        loadEnrollments(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        JPanel enrollPanel = new JPanel();
        enrollPanel.add(new JLabel("Student:"));
        JComboBox<String> comboStudents = new JComboBox<>();
        enrollPanel.add(comboStudents);
        enrollPanel.add(new JLabel("Module:"));
        JComboBox<String> comboModules = new JComboBox<>();
        enrollPanel.add(comboModules);

        JButton btnEnroll = new JButton("Enroll Student");
        btnEnroll.setBackground(new Color(52, 168, 120)); btnEnroll.setForeground(Color.WHITE);
        enrollPanel.add(btnEnroll);

        JPanel unenrollPanel = new JPanel();
        JButton btnUnenroll = new JButton("Drop Selected Enrollment");
        btnUnenroll.setBackground(new Color(220, 53, 69)); btnUnenroll.setForeground(Color.WHITE);
        unenrollPanel.add(btnUnenroll);

        bottomPanel.add(enrollPanel);
        bottomPanel.add(unenrollPanel);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        try (Connection conn = DBConnection.getConnection()) {
            try (ResultSet rs = conn.prepareStatement("SELECT reg_no, full_name FROM students").executeQuery()) {
                while (rs.next()) comboStudents.addItem(rs.getString(1) + " - " + rs.getString(2));
            }
            try (ResultSet rs = conn.prepareStatement("SELECT module_code, module_name FROM modules").executeQuery()) {
                while (rs.next()) comboModules.addItem(rs.getString(1) + " - " + rs.getString(2));
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        btnEnroll.addActionListener(e -> {
            if (comboStudents.getSelectedItem() == null || comboModules.getSelectedItem() == null) return;
            String regNo = comboStudents.getSelectedItem().toString().split(" - ")[0];
            String modCode = comboModules.getSelectedItem().toString().split(" - ")[0];
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT IGNORE INTO enrollments (reg_no, module_code) VALUES (?, ?)")) {
                stmt.setString(1, regNo); stmt.setString(2, modCode); 
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Enrolled successfully!");
                model.setRowCount(0); loadEnrollments(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnUnenroll.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select an enrollment first."); return; }
            String regNo = (String) model.getValueAt(row, 0);
            String modCode = (String) model.getValueAt(row, 1);
            try (Connection conn = DBConnection.getConnection()) {
                try (PreparedStatement check = conn.prepareStatement("SELECT COUNT(*) FROM marks WHERE reg_no = ? AND module_code = ?")) {
                    check.setString(1, regNo); check.setString(2, modCode);
                    ResultSet rs = check.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "Cannot drop: Student already has marks in this module!");
                        return;
                    }
                }
                conn.prepareStatement("DELETE FROM enrollments WHERE reg_no = '" + regNo + "' AND module_code = '" + modCode + "'").executeUpdate();
                JOptionPane.showMessageDialog(this, "Enrollment dropped.");
                model.setRowCount(0); loadEnrollments(model);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        return panel;
    }

    private void loadEnrollments(DefaultTableModel model) {
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT reg_no, module_code FROM enrollments").executeQuery()) {
            while (rs.next()) { model.addRow(new Object[]{rs.getString(1), rs.getString(2)}); }
        } catch (Exception e) { e.printStackTrace(); }
    }
}