package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.dao.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class AuditPanel extends JPanel {
    public AuditPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        JLabel lblTitle = new JLabel(" System Audit Log (Admin Only)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(lblTitle, BorderLayout.NORTH);

        String[] cols = {"Date/Time", "User ID", "Action Type", "Student Reg No", "Module", "Old Value", "New Value"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.prepareStatement("SELECT * FROM audit_log ORDER BY changed_at DESC").executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getTimestamp("changed_at"), 
                    rs.getInt("user_id"), 
                    rs.getString("action_type"),
                    rs.getString("target_reg_no"), 
                    rs.getString("module_code"), 
                    rs.getString("old_value"), 
                    rs.getString("new_value")
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}