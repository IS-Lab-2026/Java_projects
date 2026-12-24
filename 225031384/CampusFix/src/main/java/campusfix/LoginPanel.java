package campusfix;

public final class LoginPanel extends javax.swing.JPanel {
    public LoginPanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        headerPanel = new javax.swing.JPanel();
        headingLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        credentialsPanel = new javax.swing.JPanel();
        usernameLabel = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        passwordLabel = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        signInButton = new javax.swing.JButton();
        backButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xE9EEF5));
        headerPanel.setBackground(new java.awt.Color(0x0C2347));
        headingLabel.setText("Admin Login");
        headingLabel.setFont(new java.awt.Font("Dialog", 1, 29));
        headingLabel.setForeground(new java.awt.Color(0xFFFFFF));
        subtitleLabel.setText("Sign in to CampusFix.");
        subtitleLabel.setFont(new java.awt.Font("Dialog", 0, 14));
        subtitleLabel.setForeground(new java.awt.Color(0xFFFFFF));
        credentialsPanel.setBackground(new java.awt.Color(0xFFFFFF));
        usernameLabel.setText("Username");
        usernameLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        usernameLabel.setForeground(new java.awt.Color(0x0C2347));
        usernameField.setColumns(24);
        passwordLabel.setText("Password");
        passwordLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        passwordLabel.setForeground(new java.awt.Color(0x0C2347));
        passwordField.setColumns(24);
        signInButton.setText("Sign In");
        signInButton.setBackground(new java.awt.Color(0x0A52B0));
        signInButton.setForeground(new java.awt.Color(0xFFFFFF));
        signInButton.setFont(new java.awt.Font("Dialog", 1, 13));
        signInButton.setOpaque(true);
        backButton.setText("← Back");

        javax.swing.GroupLayout credentialsPanelLayout = new javax.swing.GroupLayout(credentialsPanel);
        credentialsPanel.setLayout(credentialsPanelLayout);
        credentialsPanelLayout.setHorizontalGroup(
            credentialsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(credentialsPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(usernameLabel, 0, -1, 32767)
                    .addGap(24, 24, 24))
                .addGroup(credentialsPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(usernameField, 0, -1, 32767)
                    .addGap(24, 24, 24))
                .addGroup(credentialsPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(passwordLabel, 0, -1, 32767)
                    .addGap(24, 24, 24))
                .addGroup(credentialsPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(passwordField, 0, -1, 32767)
                    .addGap(24, 24, 24))
                .addGroup(credentialsPanelLayout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(signInButton, 0, -1, 32767)
                    .addGap(24, 24, 24)));
        credentialsPanelLayout.setVerticalGroup(
            credentialsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(credentialsPanelLayout.createSequentialGroup()
                    .addGap(23, 23, 23)
                    .addGroup(credentialsPanelLayout.createSequentialGroup()
                        .addComponent(usernameLabel, -2, -1, -2)
                        .addGap(10, 10, 10)
                        .addComponent(usernameField, -2, 33, -2)
                        .addGap(10, 10, 10)
                        .addComponent(passwordLabel, -2, -1, -2)
                        .addGap(10, 10, 10)
                        .addComponent(passwordField, -2, 33, -2)
                        .addGap(10, 10, 10)
                        .addComponent(signInButton, -2, 36, -2))
                    .addGap(23, 23, 23)));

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
                    .addGap(0, 24, 32767)
                    .addComponent(credentialsPanel, -2, 380, -2)
                    .addGap(0, 24, 32767))
                .addGroup(layout.createSequentialGroup()
                    .addGap(24, 24, 24)
                    .addComponent(backButton, -2, -1, -2)
                    .addGap(0, 0, 32767)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(headerPanel, -2, -1, -2)
                    .addGap(0, 35, 32767)
                    .addComponent(credentialsPanel, -2, -1, -2)
                    .addGap(0, 35, 32767)
                    .addComponent(backButton, -2, 34, -2)
                    .addGap(18, 18, 18)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JPanel headerPanel;
    javax.swing.JLabel headingLabel;
    javax.swing.JLabel subtitleLabel;
    javax.swing.JPanel credentialsPanel;
    javax.swing.JLabel usernameLabel;
    javax.swing.JTextField usernameField;
    javax.swing.JLabel passwordLabel;
    javax.swing.JPasswordField passwordField;
    javax.swing.JButton signInButton;
    javax.swing.JButton backButton;
    // End of variables declaration//GEN-END:variables
}
