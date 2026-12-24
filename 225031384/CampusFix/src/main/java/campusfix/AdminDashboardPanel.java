package campusfix;

public final class AdminDashboardPanel extends javax.swing.JPanel {
    public AdminDashboardPanel() {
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
        totalCard = new javax.swing.JPanel();
        totalLabel = new javax.swing.JLabel();
        totalValue = new javax.swing.JLabel();
        openCard = new javax.swing.JPanel();
        openLabel = new javax.swing.JLabel();
        openValue = new javax.swing.JLabel();
        progressCard = new javax.swing.JPanel();
        progressLabel = new javax.swing.JLabel();
        progressValue = new javax.swing.JLabel();
        resolvedCard = new javax.swing.JPanel();
        resolvedLabel = new javax.swing.JLabel();
        resolvedValue = new javax.swing.JLabel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        statusFilter = new javax.swing.JComboBox<>();
        clearButton = new javax.swing.JButton();
        assignButton = new javax.swing.JButton();
        closeButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xE9EEF5));
        headerPanel.setBackground(new java.awt.Color(0x0C2347));
        headingLabel.setText("CampusFix");
        headingLabel.setFont(new java.awt.Font("Dialog", 1, 29));
        headingLabel.setForeground(new java.awt.Color(0xFFFFFF));
        subtitleLabel.setText("University Facility & ICT Maintenance Tracker");
        subtitleLabel.setFont(new java.awt.Font("Dialog", 0, 14));
        subtitleLabel.setForeground(new java.awt.Color(0xFFFFFF));
        tableScroll.setViewportView(ticketTable);
        ticketTable.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0],
                new String[]{"Ticket ID", "Building / Room", "Category", "Urgency", "Technician", "Status"}) {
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
        reportButton.setText("+ Log Fault");
        reportButton.setBackground(new java.awt.Color(0x0A52B0));
        reportButton.setForeground(new java.awt.Color(0xFFFFFF));
        reportButton.setFont(new java.awt.Font("Dialog", 1, 13));
        reportButton.setOpaque(true);
        totalCard.setBackground(new java.awt.Color(0xFFFFFF));
        totalLabel.setText("Total tickets");
        totalLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        totalLabel.setForeground(new java.awt.Color(0x0C2347));
        totalValue.setText("0");
        totalValue.setFont(new java.awt.Font("Dialog", 1, 29));
        totalValue.setForeground(new java.awt.Color(0x0C2347));
        openCard.setBackground(new java.awt.Color(0xFFFFFF));
        openLabel.setText("Open");
        openLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        openLabel.setForeground(new java.awt.Color(0x0C2347));
        openValue.setText("0");
        openValue.setFont(new java.awt.Font("Dialog", 1, 29));
        openValue.setForeground(new java.awt.Color(0x8A4404));
        progressCard.setBackground(new java.awt.Color(0xFFFFFF));
        progressLabel.setText("In progress");
        progressLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        progressLabel.setForeground(new java.awt.Color(0x0C2347));
        progressValue.setText("0");
        progressValue.setFont(new java.awt.Font("Dialog", 1, 29));
        progressValue.setForeground(new java.awt.Color(0x0A52B0));
        resolvedCard.setBackground(new java.awt.Color(0xFFFFFF));
        resolvedLabel.setText("Resolved");
        resolvedLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        resolvedLabel.setForeground(new java.awt.Color(0x0C2347));
        resolvedValue.setText("0");
        resolvedValue.setFont(new java.awt.Font("Dialog", 1, 29));
        resolvedValue.setForeground(new java.awt.Color(0x0D6835));
        searchLabel.setText("Search");
        searchLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        searchLabel.setForeground(new java.awt.Color(0x0C2347));
        searchField.setToolTipText("Ticket ID, building / room, or status");
        statusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All statuses", "Open", "In Progress", "Resolved"}));
        clearButton.setText("Clear");
        assignButton.setText("Assign / Update");
        closeButton.setText("Close Ticket");

        javax.swing.GroupLayout resolvedCardLayout = new javax.swing.GroupLayout(resolvedCard);
        resolvedCard.setLayout(resolvedCardLayout);
        resolvedCardLayout.setHorizontalGroup(
            resolvedCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(resolvedCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(resolvedLabel, 0, -1, 32767)
                    .addGap(12, 12, 12))
                .addGroup(resolvedCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(resolvedValue, 0, -1, 32767)
                    .addGap(12, 12, 12)));
        resolvedCardLayout.setVerticalGroup(
            resolvedCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(resolvedCardLayout.createSequentialGroup()
                    .addGap(9, 9, 9)
                    .addGroup(resolvedCardLayout.createSequentialGroup()
                        .addComponent(resolvedLabel, -2, -1, -2)
                        .addGap(3, 3, 3)
                        .addComponent(resolvedValue, -2, -1, -2))
                    .addGap(9, 9, 9)));

        javax.swing.GroupLayout progressCardLayout = new javax.swing.GroupLayout(progressCard);
        progressCard.setLayout(progressCardLayout);
        progressCardLayout.setHorizontalGroup(
            progressCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(progressCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(progressLabel, 0, -1, 32767)
                    .addGap(12, 12, 12))
                .addGroup(progressCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(progressValue, 0, -1, 32767)
                    .addGap(12, 12, 12)));
        progressCardLayout.setVerticalGroup(
            progressCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(progressCardLayout.createSequentialGroup()
                    .addGap(9, 9, 9)
                    .addGroup(progressCardLayout.createSequentialGroup()
                        .addComponent(progressLabel, -2, -1, -2)
                        .addGap(3, 3, 3)
                        .addComponent(progressValue, -2, -1, -2))
                    .addGap(9, 9, 9)));

        javax.swing.GroupLayout openCardLayout = new javax.swing.GroupLayout(openCard);
        openCard.setLayout(openCardLayout);
        openCardLayout.setHorizontalGroup(
            openCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(openCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(openLabel, 0, -1, 32767)
                    .addGap(12, 12, 12))
                .addGroup(openCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(openValue, 0, -1, 32767)
                    .addGap(12, 12, 12)));
        openCardLayout.setVerticalGroup(
            openCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(openCardLayout.createSequentialGroup()
                    .addGap(9, 9, 9)
                    .addGroup(openCardLayout.createSequentialGroup()
                        .addComponent(openLabel, -2, -1, -2)
                        .addGap(3, 3, 3)
                        .addComponent(openValue, -2, -1, -2))
                    .addGap(9, 9, 9)));

        javax.swing.GroupLayout totalCardLayout = new javax.swing.GroupLayout(totalCard);
        totalCard.setLayout(totalCardLayout);
        totalCardLayout.setHorizontalGroup(
            totalCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(totalCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(totalLabel, 0, -1, 32767)
                    .addGap(12, 12, 12))
                .addGroup(totalCardLayout.createSequentialGroup()
                    .addGap(12, 12, 12)
                    .addComponent(totalValue, 0, -1, 32767)
                    .addGap(12, 12, 12)));
        totalCardLayout.setVerticalGroup(
            totalCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(totalCardLayout.createSequentialGroup()
                    .addGap(9, 9, 9)
                    .addGroup(totalCardLayout.createSequentialGroup()
                        .addComponent(totalLabel, -2, -1, -2)
                        .addGap(3, 3, 3)
                        .addComponent(totalValue, -2, -1, -2))
                    .addGap(9, 9, 9)));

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
                        .addComponent(totalCard, 108, 190, 32767)
                        .addGap(10, 10, 10)
                        .addComponent(openCard, 108, 190, 32767)
                        .addGap(10, 10, 10)
                        .addComponent(progressCard, 108, 190, 32767)
                        .addGap(10, 10, 10)
                        .addComponent(resolvedCard, 108, 190, 32767))
                    .addGap(24, 24, 24))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(searchLabel, -2, -1, -2)
                        .addGap(10, 10, 10)
                        .addComponent(searchField, 105, 260, 32767)
                        .addGap(10, 10, 10)
                        .addComponent(statusFilter, -2, 143, -2)
                        .addGap(10, 10, 10)
                        .addComponent(clearButton, -2, -1, -2)
                        .addGap(10, 10, 10)
                        .addComponent(reportButton, -2, -1, -2))
                    .addGap(24, 24, 24))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(selectionLabel, -2, -1, -2)
                        .addGap(0, 12, 32767)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(detailsButton, -2, -1, -2)
                            .addGap(10, 10, 10)
                            .addComponent(assignButton, -2, -1, -2)
                            .addGap(10, 10, 10)
                            .addComponent(closeButton, -2, -1, -2)))
                    .addGap(24, 24, 24)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(headerPanel, -2, -1, -2)
                    .addGap(16, 16, 16)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(totalCard, -2, -1, -2)
                        .addComponent(openCard, -2, -1, -2)
                        .addComponent(progressCard, -2, -1, -2)
                        .addComponent(resolvedCard, -2, -1, -2))
                    .addGap(15, 15, 15)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(searchLabel, -2, -1, -2)
                        .addComponent(searchField, -2, 33, -2)
                        .addComponent(statusFilter, -2, 33, -2)
                        .addComponent(clearButton, -2, 33, -2)
                        .addComponent(reportButton, -2, 33, -2))
                    .addGap(12, 12, 12)
                    .addComponent(tableScroll, 140, 305, 32767)
                    .addGap(10, 10, 10)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(selectionLabel, -2, -1, -2)
                        .addComponent(detailsButton, -2, 32, -2)
                        .addComponent(assignButton, -2, 32, -2)
                        .addComponent(closeButton, -2, 32, -2))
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
    javax.swing.JPanel totalCard;
    javax.swing.JLabel totalLabel;
    javax.swing.JLabel totalValue;
    javax.swing.JPanel openCard;
    javax.swing.JLabel openLabel;
    javax.swing.JLabel openValue;
    javax.swing.JPanel progressCard;
    javax.swing.JLabel progressLabel;
    javax.swing.JLabel progressValue;
    javax.swing.JPanel resolvedCard;
    javax.swing.JLabel resolvedLabel;
    javax.swing.JLabel resolvedValue;
    javax.swing.JLabel searchLabel;
    javax.swing.JTextField searchField;
    javax.swing.JComboBox<String> statusFilter;
    javax.swing.JButton clearButton;
    javax.swing.JButton assignButton;
    javax.swing.JButton closeButton;
    // End of variables declaration//GEN-END:variables
}
