package com.mycompany.mudiclinic;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardOverviewPanel extends JPanel {
    private ReportDAO reportDAO;

    public DashboardOverviewPanel() {
        reportDAO = new ReportDAO();
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(244, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- TOP: KPI CARDS ---
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        kpiPanel.setBackground(new Color(244, 246, 248));
        kpiPanel.setPreferredSize(new Dimension(0, 110));

        kpiPanel.add(createKpiCard("Total Patients", String.valueOf(reportDAO.getTotalPatients()), new Color(14, 124, 123)));
        kpiPanel.add(createKpiCard("Total Doctors", String.valueOf(reportDAO.getTotalDoctors()), new Color(27, 73, 101)));
        kpiPanel.add(createKpiCard("Today's Appointments", String.valueOf(reportDAO.getTodayAppointments()), new Color(232, 163, 61)));
        kpiPanel.add(createKpiCard("Completed Appointments", String.valueOf(reportDAO.getCompletedAppointments()), new Color(46, 158, 91)));

        // --- CENTER: TODAY'S APPOINTMENTS TABLE ---
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel("Today's Appointments");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(27, 73, 101));
        tablePanel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Patient", "Doctor", "Time", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(27, 73, 101));
        table.getTableHeader().setForeground(Color.WHITE);

        List<Object[]> todayList = reportDAO.getTodayAppointmentsList();
        for (Object[] row : todayList) {
            model.addRow(row);
        }

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(kpiPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(5, 0, 0, 0, accentColor),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(Color.GRAY);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblValue.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }
}