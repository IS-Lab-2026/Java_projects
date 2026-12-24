package campusfix;

public final class StudentDashboardPanel extends javax.swing.JPanel {
    public StudentDashboardPanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        headerPanel = new javax.swing.JPanel();
        headingLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        tableScroll = new javax.swing.JScrollPane();
        ticketTable = new javax.swing.JTable();
        selectionLabel = new javax.swing.JLabel();
        detailsButton = new javax.swing.JButton();
        backButton = new javax.swing.JButton();
        logoutButton = new javax.swing.JButton();
        reportButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xE9EEF5));
        headerPanel.setBackground(new java.awt.Color(0x0C2347));
        headingLabel.setText("My Tickets");
        headingLabel.setFont(new java.awt.Font("Dialog", 1, 29));
        headingLabel.setForeground(new java.awt.Color(0xFFFFFF));
        subtitleLabel.setText("Track your reported faults.");
        subtitleLabel.setFont(new java.awt.Font("Dialog", 0, 14));
        subtitleLabel.setForeground(new java.awt.Color(0xFFFFFF));
        tableScroll.setViewportView(ticketTable);
        ticketTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0],
                new String[]{"Ticket ID", "Building / Room", "Category", "Urgency", "Reported At", "Status"}) {
            @Override public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        ticketTable.setFillsViewportHeight(true);
        ticketTable.setRowHeight(31);
        selectionLabel.setText("Select a ticket to view its details.");
        selectionLabel.setFont(new java.awt.Font("Dialog", 0, 13));
        selectionLabel.setForeground(new java.awt.Color(0x3E516A));
        detailsButton.setText("View Details");
        backButton.setText("← Back");
        logoutButton.setText("Logout");
        reportButton.setText("+ Report a Fault");
        reportButton.setBackground(new java.awt.Color(0x0A52B0));
        reportButton.setForeground(new java.awt.Color(0xFFFFFF));
        reportButton.setFont(new java.awt.Font("Dialog", 1, 13));
        reportButton.setOpaque(true);

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(headerPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(headingLabel, 0, -1, 32767)
                    .addGap(24, 24, 24))
                .addGroup(headerPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(subtitleLabel, 0, -1, 32767)
                    .addGap(24, 24, 24)));
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(headerPanelLayout.createSequentialGroup()
                    .addGap(13, 13, 13)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(headingLabel, -2, -1, -2)
                        .addGap(5, 5, 5)
                        .addComponent(subtitleLabel, -2, -1, -2))
                    .addGap(13, 13, 13)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, 0, -1, 32767)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(tableScroll, 600, 795, 32767)
                    .addGap(24, 24, 24))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(backButton, -2, -1, -2)
                        .addGap(0, 0, 32767)
                        .addComponent(logoutButton, -2, -1, -2))
                    .addGap(24, 24, 24))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, 32767)
                        .addComponent(reportButton, -2, -1, -2))
                    .addGap(24, 24, 24))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(selectionLabel, -2, -1, -2)
                        .addGap(0, 12, 32767)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(detailsButton, -2, -1, -2)))
                    .addGap(24, 24, 24)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(headerPanel, -2, -1, -2)
                    .addGap(16, 16, 16)
                    .addComponent(reportButton, -2, 34, -2)
                    .addGap(12, 12, 12)
                    .addComponent(tableScroll, 140, 305, 32767)
                    .addGap(10, 10, 10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(selectionLabel, -2, -1, -2)
                        .addComponent(detailsButton, -2, 32, -2))
                    .addGap(10, 10, 10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(backButton, -2, 33, -2)
                        .addComponent(logoutButton, -2, 33, -2))
                    .addGap(15, 15, 15)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JPanel headerPanel;
    javax.swing.JLabel headingLabel;
    javax.swing.JLabel subtitleLabel;
    javax.swing.JScrollPane tableScroll;
    javax.swing.JTable ticketTable;
    javax.swing.JLabel selectionLabel;
    javax.swing.JButton detailsButton;
    javax.swing.JButton backButton;
    javax.swing.JButton logoutButton;
    javax.swing.JButton reportButton;
    // End of variables declaration//GEN-END:variables
}
