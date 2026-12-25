package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.controller.GradeCalculator;
import com.mycompany.studentgrademanager.dao.DBConnection;
import com.mycompany.studentgrademanager.model.User;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class StudentPanel extends JPanel {
    private final User student;
    private DefaultTableModel leaderboardModel;

    public StudentPanel(User student) {
        this.student = student;
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        JPanel topPanel = new JPanel(null);
        topPanel.setPreferredSize(new Dimension(0, 200));
        topPanel.setBackground(new Color(248, 250, 252));

        JLabel lblWelcome = new JLabel("Welcome back, " + student.getUsername());
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblWelcome.setBounds(30, 20, 400, 30);
        topPanel.add(lblWelcome);

        double avg = getAverage();
        PercentageCirclePanel circle = new PercentageCirclePanel(avg);
        circle.setBounds(30, 70, 120, 120);
        topPanel.add(circle);

        JButton btnEnroll = new JButton("Enroll in New Module");
        btnEnroll.setBounds(180, 100, 180, 35);
        btnEnroll.setBackground(new Color(52, 168, 120));
        btnEnroll.setForeground(Color.WHITE);
        btnEnroll.addActionListener(e -> enrollModule());
        topPanel.add(btnEnroll);

        JButton btnDrop = new JButton("Drop a Module");
        btnDrop.setBounds(370, 100, 180, 35);
        btnDrop.setBackground(new Color(220, 53, 69));
        btnDrop.setForeground(Color.WHITE);
        btnDrop.addActionListener(e -> dropModule());
        topPanel.add(btnDrop);

        add(topPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("University Leaderboard"));
        
        String[] cols = {"Rank", "Reg No", "Average Score", "Grade"};
        leaderboardModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(leaderboardModel);
        loadLeaderboard();
        
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);
    }

    private double getAverage() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT AVG(total) FROM marks WHERE reg_no = ?")) {
            stmt.setString(1, student.getUsername());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {}
        return 0.0;
    }

    private void loadLeaderboard() {
        List<Object[]> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT reg_no, AVG(total) as avg FROM marks GROUP BY reg_no").executeQuery()) {
            while (rs.next()) list.add(new Object[]{rs.getString(1), rs.getDouble(2)});
        } catch (Exception e) {}
        
        list.sort((a, b) -> Double.compare((double)b[1], (double)a[1]));
        for (int i = 0; i < list.size(); i++) {
            double val = (double) list.get(i)[1];
            leaderboardModel.addRow(new Object[]{i + 1, list.get(i)[0], String.format("%.1f%%", val), GradeCalculator.calculateGrade(val)});
        }
    }

    private void enrollModule() {
        JComboBox<String> combo = new JComboBox<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT module_code FROM modules WHERE module_code NOT IN (SELECT module_code FROM enrollments WHERE reg_no = ?)")) {
            stmt.setString(1, student.getUsername());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) combo.addItem(rs.getString(1));
        } catch (Exception e) {}

        int res = JOptionPane.showConfirmDialog(this, combo, "Select Module to Enroll", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION && combo.getSelectedItem() != null) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO enrollments (reg_no, module_code) VALUES (?, ?)")) {
                stmt.setString(1, student.getUsername());
                stmt.setString(2, combo.getSelectedItem().toString());
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Enrolled successfully!");
            } catch (Exception e) {}
        }
    }

    private void dropModule() {
        JComboBox<String> combo = new JComboBox<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT module_code FROM enrollments WHERE reg_no = ?")) {
            stmt.setString(1, student.getUsername());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) combo.addItem(rs.getString(1));
        } catch (Exception e) {}

        int res = JOptionPane.showConfirmDialog(this, combo, "Select Module to Drop", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION && combo.getSelectedItem() != null) {
            String mod = combo.getSelectedItem().toString();
            try (Connection conn = DBConnection.getConnection()) {
                try (PreparedStatement check = conn.prepareStatement("SELECT * FROM marks WHERE reg_no = ? AND module_code = ?")) {
                    check.setString(1, student.getUsername());
                    check.setString(2, mod);
                    ResultSet rs = check.executeQuery();
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Cannot drop: You already have marks for this module!", "Access Denied", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM enrollments WHERE reg_no = ? AND module_code = ?")) {
                    del.setString(1, student.getUsername());
                    del.setString(2, mod);
                    del.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Module Dropped Successfully!");
                }
            } catch (Exception e) {}
        }
    }
}