package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.controller.GradeCalculator;
import com.mycompany.studentgrademanager.dao.DBConnection;
import com.mycompany.studentgrademanager.dao.MarkDAO;
import com.mycompany.studentgrademanager.model.User;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LecturerPanel extends JPanel {
    private final User lecturer;
    private JComboBox<String> comboMods;
    private JTextField txtReg, txtCA, txtExam;
    private DefaultTableModel tableModel;

    public LecturerPanel(User lecturer) {
        this.lecturer = lecturer;
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        JPanel formPanel = new JPanel(null);
        formPanel.setPreferredSize(new Dimension(0, 150));
        formPanel.setBackground(new Color(248, 250, 252));
        
        JLabel lblTitle = new JLabel("Enter / Update Marks");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setBounds(30, 20, 300, 30);
        formPanel.add(lblTitle);

        JLabel lblReg = new JLabel("Student Reg No:"); lblReg.setBounds(30, 60, 120, 25); formPanel.add(lblReg);
        txtReg = new JTextField(); txtReg.setBounds(30, 85, 150, 30); formPanel.add(txtReg);

        JLabel lblMod = new JLabel("Your Module:"); lblMod.setBounds(200, 60, 100, 25); formPanel.add(lblMod);
        comboMods = new JComboBox<>();
        comboMods.setBounds(200, 85, 150, 30); formPanel.add(comboMods);

        JLabel lblCA = new JLabel("CA (0-40):"); lblCA.setBounds(370, 60, 100, 25); formPanel.add(lblCA);
        txtCA = new JTextField(); txtCA.setBounds(370, 85, 80, 30); formPanel.add(txtCA);

        JLabel lblExam = new JLabel("Exam (0-60):"); lblExam.setBounds(470, 60, 100, 25); formPanel.add(lblExam);
        txtExam = new JTextField(); txtExam.setBounds(470, 85, 80, 30); formPanel.add(txtExam);

        JButton btnSave = new JButton("Save Mark");
        btnSave.setBounds(570, 85, 120, 30);
        btnSave.setBackground(new Color(52, 168, 120)); btnSave.setForeground(Color.WHITE);
        formPanel.add(btnSave);
        add(formPanel, BorderLayout.NORTH);

        String[] cols = {"Reg No", "Student Name", "Module", "CA", "Exam", "Total", "Grade"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadModules();
        refreshTable();

        btnSave.addActionListener(e -> {
            try {
                double ca = Double.parseDouble(txtCA.getText());
                double exam = Double.parseDouble(txtExam.getText());
                if(ca > 40 || exam > 60) { JOptionPane.showMessageDialog(this, "Check max marks!"); return;}
                
                double total = GradeCalculator.calculateTotal(ca, exam);
                String grade = GradeCalculator.calculateGrade(total);
                
                String res = MarkDAO.saveMark(lecturer.getUserId(), txtReg.getText().trim(), comboMods.getSelectedItem().toString(), ca, exam, total, grade, GradeCalculator.calculateRemark(total));
                
                if ("SUCCESS".equals(res)) {
                    JOptionPane.showMessageDialog(this, "Mark Saved to Cloud!");
                    txtCA.setText(""); txtExam.setText(""); txtReg.setText("");
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(this, res);
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid numbers."); }
        });
    }

    private void loadModules() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT module_code FROM modules WHERE lecturer_id = (SELECT lecturer_id FROM lecturers WHERE user_id = ?)")) {
            stmt.setInt(1, lecturer.getUserId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) comboMods.addItem(rs.getString(1));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        
        // SIMPLIFIED QUERY: Using a subquery to avoid complex joins failing on TiDB
        String sql = "SELECT e.reg_no, s.full_name, e.module_code, m.cat, m.exam, m.total, m.grade " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.reg_no = s.reg_no " +
                     "LEFT JOIN marks m ON e.reg_no = m.reg_no AND e.module_code = m.module_code " +
                     "WHERE e.module_code IN (SELECT module_code FROM modules WHERE lecturer_id = (SELECT lecturer_id FROM lecturers WHERE user_id = ?))";
                     
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lecturer.getUserId());
            ResultSet rs = stmt.executeQuery();
            
            int rowCount = 0;
            while (rs.next()) {
                rowCount++;
                String grade = rs.getString(7);
                tableModel.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString(3), 
                    rs.getObject(4) == null ? "-" : rs.getDouble(4), 
                    rs.getObject(5) == null ? "-" : rs.getDouble(5), 
                    rs.getObject(6) == null ? "-" : rs.getDouble(6), 
                    grade == null ? "Pending" : grade
                });
            }
            // Force the table to redraw
            tableModel.fireTableDataChanged();
            System.out.println("DEBUG: Rows found for this lecturer: " + rowCount);
            
        } catch (Exception e) { 
            System.out.println("DEBUG ERROR: " + e.getMessage());
            e.printStackTrace(); 
        }
    }
}