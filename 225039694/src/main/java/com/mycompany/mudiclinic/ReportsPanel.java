package com.mycompany.mudiclinic;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportsPanel extends JPanel {
    private ReportDAO reportDAO;

    public ReportsPanel() {
        reportDAO = new ReportDAO();
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(244, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("System Reports — Doctor Workload");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(27, 73, 101));
        add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Doctor Name", "Total Appointments"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(27, 73, 101));
        table.getTableHeader().setForeground(Color.WHITE);

        List<Object[]> workload = reportDAO.getDoctorWorkload();
        for (Object[] row : workload) {
            model.addRow(row);
        }

        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}