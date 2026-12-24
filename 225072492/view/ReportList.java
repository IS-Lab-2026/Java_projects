/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.WaterReport;

public class ReportList extends JPanel {

    private final JTextField txtSearch;
    private final JComboBox<String> cmbFilterType;
    private final JComboBox<String> cmbFilterStatus;
    private final JButton btnSearch;
    private final JButton btnResetFilters;

    private final JTable reportsTable;
    private final DefaultTableModel tableModel;

    private final JComboBox<String> cmbNewStatus;
    private final JButton btnUpdateStatus;

    public ReportList() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 248, 252));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // 1. Top Title & Search/Filter Bar
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        JLabel title = new JLabel("Reported Water Problems & Progress Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        topSection.add(title, BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        txtSearch = new JTextField(16);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        cmbFilterType = new JComboBox<>(new String[]{
            "All Types", "Water Shortage", "Leaking Pipe", "Broken Pipe", "Low Water Pressure", "Water Contamination"
        });
        cmbFilterStatus = new JComboBox<>(new String[]{
            "All Statuses", "Pending", "In Progress", "Resolved"
        });

        btnSearch = new JButton("Search / Filter");
        btnSearch.setBackground(new Color(14, 116, 144));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);

        btnResetFilters = new JButton("Reset");

        filterBar.add(new JLabel("Keyword:"));
        filterBar.add(txtSearch);
        filterBar.add(new JLabel("Type:"));
        filterBar.add(cmbFilterType);
        filterBar.add(new JLabel("Status:"));
        filterBar.add(cmbFilterStatus);
        filterBar.add(btnSearch);
        filterBar.add(btnResetFilters);

        topSection.add(filterBar, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        // 2. Center Data Table
        String[] columns = {"ID", "Problem Type", "Location", "Description", "Status", "Date Reported"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportsTable = new JTable(tableModel);
        reportsTable.setRowHeight(28);
        reportsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reportsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        reportsTable.getTableHeader().setBackground(new Color(226, 232, 240));
        reportsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        reportsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        reportsTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        reportsTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        reportsTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        reportsTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        reportsTable.getColumnModel().getColumn(5).setPreferredWidth(100);

        JScrollPane tableScroll = new JScrollPane(reportsTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        add(tableScroll, BorderLayout.CENTER);

        // 3. Bottom Progress Tracking Action Bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel infoLabel = new JLabel("Select a report row above to update progress:");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        cmbNewStatus = new JComboBox<>(new String[]{"Pending", "In Progress", "Resolved"});
        btnUpdateStatus = new JButton("Update Status");
        btnUpdateStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnUpdateStatus.setBackground(new Color(22, 163, 74));
        btnUpdateStatus.setForeground(Color.WHITE);
        btnUpdateStatus.setFocusPainted(false);

        statusBar.add(infoLabel);
        statusBar.add(cmbNewStatus);
        statusBar.add(btnUpdateStatus);

        add(statusBar, BorderLayout.SOUTH);
    }

    public void displayReports(List<WaterReport> reports) {
        tableModel.setRowCount(0);
        for (WaterReport r : reports) {
            tableModel.addRow(new Object[]{
                r.getId(),
                r.getProblemType(),
                r.getLocation(),
                r.getDescription(),
                r.getStatus(),
                r.getDateReported()
            });
        }
    }

    public int getSelectedReportId() {
        int row = reportsTable.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        return Integer.parseInt(tableModel.getValueAt(row, 0).toString());
    }

    public void resetFilters() {
        txtSearch.setText("");
        cmbFilterType.setSelectedIndex(0);
        cmbFilterStatus.setSelectedIndex(0);
    }

    public String getSearchKeyword() {
        return txtSearch.getText();
    }

    public String getSelectedTypeFilter() {
        return (String) cmbFilterType.getSelectedItem();
    }

    public String getSelectedStatusFilter() {
        return (String) cmbFilterStatus.getSelectedItem();
    }

    public String getSelectedNewStatus() {
        return (String) cmbNewStatus.getSelectedItem();
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }

    public JButton getBtnResetFilters() {
        return btnResetFilters;
    }

    public JButton getBtnUpdateStatus() {
        return btnUpdateStatus;
    }
}