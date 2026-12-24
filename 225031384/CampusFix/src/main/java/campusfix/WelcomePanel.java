package campusfix;

public final class WelcomePanel extends javax.swing.JPanel {
    public WelcomePanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        headerPanel = new javax.swing.JPanel();
        headingLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        adminCard = new javax.swing.JPanel();
        adminTitle = new javax.swing.JLabel();
        adminSummary = new javax.swing.JLabel();
        adminButton = new javax.swing.JButton();
        studentCard = new javax.swing.JPanel();
        studentTitle = new javax.swing.JLabel();
        studentSummary = new javax.swing.JLabel();
        studentButton = new javax.swing.JButton();
        exitButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xE9EEF5));
        headerPanel.setBackground(new java.awt.Color(0x0C2347));
        headingLabel.setText("Welcome to CampusFix");
        headingLabel.setFont(new java.awt.Font("Dialog", 1, 37));
        headingLabel.setForeground(new java.awt.Color(0xFFFFFF));
        headingLabel.setHorizontalAlignment(0);
        subtitleLabel.setText("University Facility & ICT Maintenance Tracker");
        subtitleLabel.setFont(new java.awt.Font("Dialog", 0, 17));
        subtitleLabel.setForeground(new java.awt.Color(0xFFFFFF));
        subtitleLabel.setHorizontalAlignment(0);
        adminCard.setBackground(new java.awt.Color(0xFFFFFF));
        adminTitle.setText("Admin");
        adminTitle.setFont(new java.awt.Font("Dialog", 1, 29));
        adminTitle.setForeground(new java.awt.Color(0x0C2347));
        adminTitle.setHorizontalAlignment(0);
        adminSummary.setText("Manage campus fault tickets");
        adminSummary.setFont(new java.awt.Font("Dialog", 0, 14));
        adminSummary.setForeground(new java.awt.Color(0x3E516A));
        adminSummary.setHorizontalAlignment(0);
        adminButton.setText("Login as Admin");
        adminButton.setBackground(new java.awt.Color(0x0A52B0));
        adminButton.setForeground(new java.awt.Color(0xFFFFFF));
        adminButton.setFont(new java.awt.Font("Dialog", 1, 13));
        adminButton.setOpaque(true);
        studentCard.setBackground(new java.awt.Color(0xFFFFFF));
        studentTitle.setText("Student");
        studentTitle.setFont(new java.awt.Font("Dialog", 1, 29));
        studentTitle.setForeground(new java.awt.Color(0x0C2347));
        studentTitle.setHorizontalAlignment(0);
        studentSummary.setText("Report a fault and track your tickets");
        studentSummary.setFont(new java.awt.Font("Dialog", 0, 14));
        studentSummary.setForeground(new java.awt.Color(0x3E516A));
        studentSummary.setHorizontalAlignment(0);
        studentButton.setText("Login as Student");
        studentButton.setBackground(new java.awt.Color(0x0A52B0));
        studentButton.setForeground(new java.awt.Color(0xFFFFFF));
        studentButton.setFont(new java.awt.Font("Dialog", 1, 13));
        studentButton.setOpaque(true);
        exitButton.setText("Exit");

        javax.swing.GroupLayout studentCardLayout = new javax.swing.GroupLayout(studentCard);
        studentCard.setLayout(studentCardLayout);
        studentCardLayout.setHorizontalGroup(
            studentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(studentCardLayout.createSequentialGroup()
                    .addGap(22, 22, 22)
                    .addComponent(studentTitle, 0, -1, 32767)
                    .addGap(22, 22, 22))
                .addGroup(studentCardLayout.createSequentialGroup()
                    .addGap(22, 22, 22)
                    .addComponent(studentSummary, 0, -1, 32767)
                    .addGap(22, 22, 22))
                .addGroup(studentCardLayout.createSequentialGroup()
                    .addGap(22, 22, 22)
                    .addComponent(studentButton, 0, -1, 32767)
                    .addGap(22, 22, 22)));
        studentCardLayout.setVerticalGroup(
            studentCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(studentCardLayout.createSequentialGroup()
                    .addGap(0, 28, 32767)
                    .addComponent(studentTitle, -2, -1, -2)
                    .addGap(12, 12, 12)
                    .addComponent(studentSummary, -2, -1, -2)
                    .addGap(27, 27, 27)
                    .addComponent(studentButton, -2, 43, -2)
                    .addGap(0, 28, 32767)));

        javax.swing.GroupLayout adminCardLayout = new javax.swing.GroupLayout(adminCard);
        adminCard.setLayout(adminCardLayout);
        adminCardLayout.setHorizontalGroup(
            adminCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(adminCardLayout.createSequentialGroup()
                    .addGap(22, 22, 22)
                    .addComponent(adminTitle, 0, -1, 32767)
                    .addGap(22, 22, 22))
                .addGroup(adminCardLayout.createSequentialGroup()
                    .addGap(22, 22, 22)
                    .addComponent(adminSummary, 0, -1, 32767)
                    .addGap(22, 22, 22))
                .addGroup(adminCardLayout.createSequentialGroup()
                    .addGap(22, 22, 22)
                    .addComponent(adminButton, 0, -1, 32767)
                    .addGap(22, 22, 22)));
        adminCardLayout.setVerticalGroup(
            adminCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(adminCardLayout.createSequentialGroup()
                    .addGap(0, 28, 32767)
                    .addComponent(adminTitle, -2, -1, -2)
                    .addGap(12, 12, 12)
                    .addComponent(adminSummary, -2, -1, -2)
                    .addGap(27, 27, 27)
                    .addComponent(adminButton, -2, 43, -2)
                    .addGap(0, 28, 32767)));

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
                    .addGap(24, 24, 24)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(headingLabel, -2, -1, -2)
                        .addGap(5, 5, 5)
                        .addComponent(subtitleLabel, -2, -1, -2))
                    .addGap(24, 24, 24)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(headerPanel, 0, -1, 32767)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(adminCard, 290, 375, 32767)
                        .addGap(16, 16, 16)
                        .addComponent(studentCard, 290, 375, 32767))
                    .addGap(24, 24, 24))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(exitButton, -2, 105, -2)
                    .addGap(0, 0, 32767)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(headerPanel, -2, -1, -2)
                    .addGap(0, 45, 32767)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(adminCard, 180, 230, 32767)
                        .addComponent(studentCard, 180, 230, 32767))
                    .addGap(0, 45, 32767)
                    .addComponent(exitButton, -2, 34, -2)
                    .addGap(18, 18, 18)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JPanel headerPanel;
    javax.swing.JLabel headingLabel;
    javax.swing.JLabel subtitleLabel;
    javax.swing.JPanel adminCard;
    javax.swing.JLabel adminTitle;
    javax.swing.JLabel adminSummary;
    javax.swing.JButton adminButton;
    javax.swing.JPanel studentCard;
    javax.swing.JLabel studentTitle;
    javax.swing.JLabel studentSummary;
    javax.swing.JButton studentButton;
    javax.swing.JButton exitButton;
    // End of variables declaration//GEN-END:variables
}
