package com.mycompany.mudiclinic;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorPanel extends JPanel {
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private DoctorDAO doctorDAO;
    private JPanel scheduleGrid;

    public DoctorPanel() {
        doctorDAO = new DoctorDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("Doctors & Availability");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(27, 73, 101));
        add(lblTitle, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.4);
        splitPane.setBorder(null);

        String[] columns = {"ID", "Doctor Name", "Department", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        doctorTable = new JTable(tableModel);
        doctorTable.setRowHeight(30);
        doctorTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        doctorTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        doctorTable.getTableHeader().setBackground(new Color(27, 73, 101));
        doctorTable.getTableHeader().setForeground(Color.WHITE);
        splitPane.setTopComponent(new JScrollPane(doctorTable));

        JPanel scheduleContainer = new JPanel(new BorderLayout());
        scheduleContainer.setBackground(Color.WHITE);
        scheduleContainer.setBorder(BorderFactory.createTitledBorder("Weekly Schedule (4 working days per doctor)"));
        
        scheduleGrid = new JPanel(new GridLayout(1, 7, 5, 5));
        scheduleGrid.setBackground(Color.WHITE);
        scheduleGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scheduleContainer.add(scheduleGrid, BorderLayout.CENTER);
        splitPane.setBottomComponent(scheduleContainer);

        add(splitPane, BorderLayout.CENTER);

        loadDoctors();

        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && doctorTable.getSelectedRow() != -1) {
                int doctorId = (int) doctorTable.getValueAt(doctorTable.getSelectedRow(), 0);
                showSchedule(doctorId);
            }
        });

        if (doctorTable.getRowCount() > 0) {
            doctorTable.setRowSelectionInterval(0, 0);
        }
    }

    private void loadDoctors() {
        tableModel.setRowCount(0);
        List<Object[]> doctors = doctorDAO.getAllDoctors();
        for (Object[] row : doctors) {
            tableModel.addRow(row);
        }
    }

    private void showSchedule(int doctorId) {
        scheduleGrid.removeAll();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        
        JPanel[] dayPanels = new JPanel[7];
        JLabel[] dayLabels = new JLabel[7];
        JLabel[] timeLabels = new JLabel[7];
        
        for (int i = 0; i < 7; i++) {
            dayPanels[i] = new JPanel(new BorderLayout());
            dayPanels[i].setBackground(new Color(230, 230, 230));
            dayPanels[i].setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            
            dayLabels[i] = new JLabel(days[i], SwingConstants.CENTER);
            dayLabels[i].setFont(new Font("Segoe UI", Font.BOLD, 12));
            
            timeLabels[i] = new JLabel("OFF", SwingConstants.CENTER);
            timeLabels[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            
            dayPanels[i].add(dayLabels[i], BorderLayout.NORTH);
            dayPanels[i].add(timeLabels[i], BorderLayout.CENTER);
            scheduleGrid.add(dayPanels[i]);
        }

        List<Object[]> schedule = doctorDAO.getDoctorAvailability(doctorId);
        for (Object[] row : schedule) {
            int dayOfWeek = (int) row[0];
            String start = row[1].toString().substring(0, 5);
            String end = row[2].toString().substring(0, 5);

            int index = dayOfWeek - 1;
            if (index >= 0 && index < 7) {
                dayPanels[index].setBackground(new Color(46, 158, 91));
                dayLabels[index].setForeground(Color.WHITE);
                timeLabels[index].setForeground(Color.WHITE);
                timeLabels[index].setText(start + " - " + end);
            }
        }
        scheduleGrid.revalidate();
        scheduleGrid.repaint();
    }
}