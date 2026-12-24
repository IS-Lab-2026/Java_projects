
package civiclink;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;


public class CivicLink extends JFrame {

    private JTextField locationField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryBox;
    private JComboBox<String> priorityBox;
    private JComboBox<String> statusBox;
    private DefaultTableModel tableModel;
    private JLabel totalReportsLabel;
private JLabel pendingReportsLabel;
private JLabel resolvedReportsLabel;
private JLabel highPriorityLabel;
private JLabel mediumPriorityLabel;
private JLabel lowPriorityLabel;

    public CivicLink() {
        setTitle("CivicLink - Community Issue Reporting System");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            Database.initialize();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed: " + e.getMessage());
        }

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Report an Issue", createReportPanel());
        tabs.addTab("View and Manage Reports", createAdminPanel());

        add(tabs);
    }

    private JPanel createReportPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new java.awt.Color(243, 246, 250));
panel.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(25, 30, 25, 30)
);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel(
                "CIVICLINK - REPORT A COMMUNITY ISSUE");
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
heading.setForeground(new java.awt.Color(24, 54, 83));
heading.setHorizontalAlignment(JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Issue Category:"), gbc);

        categoryBox = new JComboBox<>(new String[]{
            "Damaged Road",
            "Broken Streetlight",
            "Water Leakage",
            "Blocked Drainage",
            "Uncollected Waste",
            "Other"
        });

        gbc.gridx = 1;
        panel.add(categoryBox, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Location:"), gbc);

        locationField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(locationField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Priority:"), gbc);

        priorityBox = new JComboBox<>(new String[]{
            "Low", "Medium", "High"
        });

        gbc.gridx = 1;
        panel.add(priorityBox, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Description:"), gbc);

        descriptionArea = new JTextArea(5, 25);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        gbc.gridx = 1;
        panel.add(new JScrollPane(descriptionArea), gbc);

        JButton submitButton = new JButton("Submit Report");
submitButton.setBackground(new java.awt.Color(24, 54, 83));
submitButton.setForeground(java.awt.Color.WHITE);
submitButton.setFocusPainted(false);
submitButton.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
submitButton.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20)
);
        gbc.gridy = 5;
        gbc.gridx = 1;
        panel.add(submitButton, gbc);

        submitButton.addActionListener(e -> submitReport());

        return panel;
    }

    private JPanel createAdminPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new java.awt.Color(243, 246, 250));
panel.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20)
);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("ADMINISTRATOR DASHBOARD");
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
heading.setForeground(new java.awt.Color(24, 54, 83));
heading.setHorizontalAlignment(JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));

       JPanel topPanel = new JPanel(new BorderLayout());

topPanel.add(heading, BorderLayout.NORTH);

JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));

totalReportsLabel = new JLabel("<html><center><font size='3'>TOTAL REPORTS</font><br><font size='6'><b>0</b></font></center></html>", JLabel.CENTER);

pendingReportsLabel = new JLabel("<html><center><font size='3'>PENDING REPORTS</font><br><font size='6'><b>0</b></font></center></html>", JLabel.CENTER);

resolvedReportsLabel = new JLabel("<html><center><font size='3'>RESOLVED REPORTS</font><br><font size='6'><b>0</b></font></center></html>", JLabel.CENTER);
highPriorityLabel = new JLabel("HIGH PRIORITY: 0", JLabel.CENTER);

mediumPriorityLabel = new JLabel("MEDIUM PRIORITY: 0", JLabel.CENTER);

lowPriorityLabel = new JLabel("LOW PRIORITY: 0", JLabel.CENTER);

totalReportsLabel.setOpaque(true);
totalReportsLabel.setBackground(new java.awt.Color(230, 240, 250));
totalReportsLabel.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 200, 220)),
                javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)
        )
);

pendingReportsLabel.setOpaque(true);
pendingReportsLabel.setBackground(new java.awt.Color(255, 245, 220));
pendingReportsLabel.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 210, 170)),
                javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)
        )
);

resolvedReportsLabel.setOpaque(true);
resolvedReportsLabel.setBackground(new java.awt.Color(225, 245, 230));
resolvedReportsLabel.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 215, 190)),
                javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)
        )
);
highPriorityLabel.setOpaque(true);
highPriorityLabel.setBackground(new java.awt.Color(250, 225, 225));
highPriorityLabel.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 170, 170)),
                javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)
        )
);

mediumPriorityLabel.setOpaque(true);
mediumPriorityLabel.setBackground(new java.awt.Color(255, 245, 220));
mediumPriorityLabel.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 210, 170)),
                javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)
        )
);

lowPriorityLabel.setOpaque(true);
lowPriorityLabel.setBackground(new java.awt.Color(225, 245, 230));
lowPriorityLabel.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 215, 190)),
                javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)
        )
);
statsPanel.add(totalReportsLabel);
statsPanel.add(pendingReportsLabel);
statsPanel.add(resolvedReportsLabel);
statsPanel.add(highPriorityLabel);
statsPanel.add(mediumPriorityLabel);
statsPanel.add(lowPriorityLabel);
topPanel.add(statsPanel, BorderLayout.CENTER);

panel.add(topPanel, BorderLayout.NORTH);

      String[] columns = {
    "Report ID", "Category", "Location",
    "Description", "Priority", "Status",
    "Date Reported"
};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable reportTable = new JTable(tableModel);
        reportTable.setRowHeight(28);
reportTable.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 13));

reportTable.getTableHeader().setFont(
        new java.awt.Font("Arial", java.awt.Font.BOLD, 13)
);

reportTable.getTableHeader().setBackground(
        new java.awt.Color(24, 54, 83)
);

reportTable.getTableHeader().setForeground(java.awt.Color.WHITE);

reportTable.setSelectionBackground(
        new java.awt.Color(220, 232, 243)
);

reportTable.setSelectionForeground(java.awt.Color.BLACK);

reportTable.setGridColor(new java.awt.Color(220, 225, 230));
        reportTable.setRowHeight(25);
        TableRowSorter<DefaultTableModel> sorter =
        new TableRowSorter<>(tableModel);

reportTable.setRowSorter(sorter);

JTextField searchField = new JTextField(15);

        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(new JLabel("Search Reports:"));
bottomPanel.add(searchField);
searchField.addKeyListener(new java.awt.event.KeyAdapter() {
    @Override
    public void keyReleased(java.awt.event.KeyEvent e) {

        String searchText = searchField.getText();

        if (searchText.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(searchText)
                )
            );
        }
    }
});

        bottomPanel.add(new JLabel("Update selected report:"));

        statusBox = new JComboBox<>(new String[]{
            "Pending",
            "Under Review",
            "In Progress",
            "Resolved"
        });

        bottomPanel.add(statusBox);

        JButton updateButton = new JButton("Update Status");
        updateButton.setBackground(new java.awt.Color(24, 54, 83));
updateButton.setForeground(java.awt.Color.WHITE);
updateButton.setFocusPainted(false);
updateButton.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        bottomPanel.add(updateButton);
        JButton deleteButton = new JButton("Delete Report");
        deleteButton.setBackground(new java.awt.Color(160, 45, 45));
deleteButton.setForeground(java.awt.Color.WHITE);
deleteButton.setFocusPainted(false);
deleteButton.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
bottomPanel.add(deleteButton);

        updateButton.addActionListener(e -> {
            int selectedRow = reportTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(
                        this, "Please select a report first.");
                return;
            }

            int modelRow = reportTable.convertRowIndexToModel(selectedRow);

int reportId = (int) tableModel.getValueAt(
        modelRow, 0);
                  

            String newStatus =
                    (String) statusBox.getSelectedItem();

            try {
                Database.updateStatus(reportId, newStatus);
                loadReports();

                JOptionPane.showMessageDialog(
                        this, "Report status updated successfully!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this, "Could not update report: "
                        + ex.getMessage());
            }
        });
        deleteButton.addActionListener(e -> {

    int selectedRow = reportTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this, "Please select a report first.");
        return;
    }

    int modelRow = reportTable.convertRowIndexToModel(selectedRow);

    int reportId = (int) tableModel.getValueAt(modelRow, 0);

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this report?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            Database.deleteReport(reportId);
            loadReports();

            JOptionPane.showMessageDialog(
                    this, "Report deleted successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this, "Could not delete report: " + ex.getMessage());
        }
    }
});

        panel.add(bottomPanel, BorderLayout.SOUTH);

        loadReports();

        return panel;
    }

    private void submitReport() {

        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();

       if (location.isEmpty()) {
    JOptionPane.showMessageDialog(
            this,
            "Please enter the location of the issue.");
    locationField.requestFocus();
    return;
}

if (description.isEmpty()) {
    JOptionPane.showMessageDialog(
            this,
            "Please provide a description of the issue.");
    descriptionArea.requestFocus();
    return;
}

if (description.length() < 10) {
    JOptionPane.showMessageDialog(
            this,
            "Please provide a more detailed description (at least 10 characters).");
    descriptionArea.requestFocus();
    return;
}

        try {
            Database.saveReport(
                    (String) categoryBox.getSelectedItem(),
                    location,
                    description,
                    (String) priorityBox.getSelectedItem()
            );

            loadReports();

            JOptionPane.showMessageDialog(
                    this,
                    "Your community issue has been saved successfully!");

            locationField.setText("");
            descriptionArea.setText("");
            categoryBox.setSelectedIndex(0);
            priorityBox.setSelectedIndex(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save report: " + e.getMessage());
        }
    }

    private void loadReports() {

        if (tableModel == null) {
            return;
        }

        try {
            tableModel.setRowCount(0);

            List<Object[]> reports = Database.getReports();

            for (Object[] report : reports) {
                tableModel.addRow(report);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load reports: " + e.getMessage());
        }
        updateDashboardStats();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new CivicLink().setVisible(true);
        });
    }
    private void updateDashboardStats() {

    try {
        java.util.List<Object[]> reports = Database.getReports();

        int total = reports.size();
        int pending = 0;
        int resolved = 0;
int high = 0;
int medium = 0;
int low = 0;
        for (Object[] report : reports) {

            String status = report[5].toString();
String priority = report[4].toString();

if (priority.equalsIgnoreCase("High")) {
    high++;
}

if (priority.equalsIgnoreCase("Medium")) {
    medium++;
}

if (priority.equalsIgnoreCase("Low")) {
    low++;
}
            if (status.equalsIgnoreCase("Pending")) {
                pending++;
            }

            if (status.equalsIgnoreCase("Resolved")) {
                resolved++;
            }
        }

       totalReportsLabel.setText("<html><center><font size='3'>TOTAL REPORTS</font><br><font size='6'><b>" + total + "</b></font></center></html>");

pendingReportsLabel.setText("<html><center><font size='3'>PENDING REPORTS</font><br><font size='6'><b>" + pending + "</b></font></center></html>");

resolvedReportsLabel.setText("<html><center><font size='3'>RESOLVED REPORTS</font><br><font size='6'><b>" + resolved + "</b></font></center></html>");
highPriorityLabel.setText("<html><center><font size='3'>HIGH PRIORITY</font><br><font size='6'><b>" + high + "</b></font></center></html>");

mediumPriorityLabel.setText("<html><center><font size='3'>MEDIUM PRIORITY</font><br><font size='6'><b>" + medium + "</b></font></center></html>");

lowPriorityLabel.setText("<html><center><font size='3'>LOW PRIORITY</font><br><font size='6'><b>" + low + "</b></font></center></html>");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Could not update dashboard statistics: " + e.getMessage()
        );
    }
}
}
