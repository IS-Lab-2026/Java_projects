package celts;

public class AdminDashboard extends javax.swing.JFrame {
    public AdminDashboard() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        btnEquipment = new javax.swing.JButton();
        btnBorrowers = new javax.swing.JButton();
        btnRequests = new javax.swing.JButton();
        btnIssue = new javax.swing.JButton();
        btnReturns = new javax.swing.JButton();
        btnOverdue = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnAccounts = new javax.swing.JButton();
        btnPassword = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        greeting = new javax.swing.JLabel();
        total = new javax.swing.JLabel();
        available = new javax.swing.JLabel();
        borrowed = new javax.swing.JLabel();
        reserved = new javax.swing.JLabel();
        maintenance = new javax.swing.JLabel();
        overdue = new javax.swing.JLabel();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Admin Dashboard");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(876, 644));
        getContentPane().setLayout(null);
        heading.setText("   Admin Dashboard");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 860, 56);
        btnEquipment.setText("Equipment");
        btnEquipment.setBackground(new java.awt.Color(0x102e59));
        btnEquipment.setForeground(new java.awt.Color(0xffffff));
        btnEquipment.setFont(new java.awt.Font("Dialog", 1, 15));
        btnEquipment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEquipmentActionPerformed(evt);
            }
        });
        getContentPane().add(btnEquipment);
        btnEquipment.setBounds(20, 73, 210, 42);
        btnBorrowers.setText("Borrowers");
        btnBorrowers.setBackground(new java.awt.Color(0x102e59));
        btnBorrowers.setForeground(new java.awt.Color(0xffffff));
        btnBorrowers.setFont(new java.awt.Font("Dialog", 1, 15));
        btnBorrowers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBorrowersActionPerformed(evt);
            }
        });
        getContentPane().add(btnBorrowers);
        btnBorrowers.setBounds(20, 120, 210, 42);
        btnRequests.setText("Requests");
        btnRequests.setBackground(new java.awt.Color(0x102e59));
        btnRequests.setForeground(new java.awt.Color(0xffffff));
        btnRequests.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRequests.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsActionPerformed(evt);
            }
        });
        getContentPane().add(btnRequests);
        btnRequests.setBounds(20, 167, 210, 42);
        btnIssue.setText("Issue");
        btnIssue.setBackground(new java.awt.Color(0x102e59));
        btnIssue.setForeground(new java.awt.Color(0xffffff));
        btnIssue.setFont(new java.awt.Font("Dialog", 1, 15));
        btnIssue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIssueActionPerformed(evt);
            }
        });
        getContentPane().add(btnIssue);
        btnIssue.setBounds(20, 214, 210, 42);
        btnReturns.setText("Returns");
        btnReturns.setBackground(new java.awt.Color(0x102e59));
        btnReturns.setForeground(new java.awt.Color(0xffffff));
        btnReturns.setFont(new java.awt.Font("Dialog", 1, 15));
        btnReturns.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReturnsActionPerformed(evt);
            }
        });
        getContentPane().add(btnReturns);
        btnReturns.setBounds(20, 261, 210, 42);
        btnOverdue.setText("Overdue");
        btnOverdue.setBackground(new java.awt.Color(0x102e59));
        btnOverdue.setForeground(new java.awt.Color(0xffffff));
        btnOverdue.setFont(new java.awt.Font("Dialog", 1, 15));
        btnOverdue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOverdueActionPerformed(evt);
            }
        });
        getContentPane().add(btnOverdue);
        btnOverdue.setBounds(20, 308, 210, 42);
        btnReports.setText("Reports");
        btnReports.setBackground(new java.awt.Color(0x102e59));
        btnReports.setForeground(new java.awt.Color(0xffffff));
        btnReports.setFont(new java.awt.Font("Dialog", 1, 15));
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });
        getContentPane().add(btnReports);
        btnReports.setBounds(20, 355, 210, 42);
        btnAccounts.setText("Accounts");
        btnAccounts.setBackground(new java.awt.Color(0x102e59));
        btnAccounts.setForeground(new java.awt.Color(0xffffff));
        btnAccounts.setFont(new java.awt.Font("Dialog", 1, 15));
        btnAccounts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAccountsActionPerformed(evt);
            }
        });
        getContentPane().add(btnAccounts);
        btnAccounts.setBounds(20, 402, 210, 42);
        btnPassword.setText("Change Password");
        btnPassword.setBackground(new java.awt.Color(0x102e59));
        btnPassword.setForeground(new java.awt.Color(0xffffff));
        btnPassword.setFont(new java.awt.Font("Dialog", 1, 15));
        btnPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPasswordActionPerformed(evt);
            }
        });
        getContentPane().add(btnPassword);
        btnPassword.setBounds(20, 449, 210, 42);
        btnLogout.setText("Logout");
        btnLogout.setBackground(new java.awt.Color(0xba3340));
        btnLogout.setForeground(new java.awt.Color(0xffffff));
        btnLogout.setFont(new java.awt.Font("Dialog", 1, 15));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogout);
        btnLogout.setBounds(20, 496, 210, 42);
        greeting.setText("Welcome, Admin");
        greeting.setForeground(new java.awt.Color(0x102b48));
        greeting.setFont(new java.awt.Font("Dialog", 1, 25));
        getContentPane().add(greeting);
        greeting.setBounds(260, 76, 555, 52);
        total.setText("Total     0");
        total.setHorizontalAlignment(0);
        total.setBackground(new java.awt.Color(0xb6dafa));
        total.setOpaque(true);
        total.setForeground(new java.awt.Color(0x102b48));
        total.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(total);
        total.setBounds(260, 144, 570, 54);
        available.setText("Available     0");
        available.setHorizontalAlignment(0);
        available.setBackground(new java.awt.Color(0xbcf0cf));
        available.setOpaque(true);
        available.setForeground(new java.awt.Color(0x102b48));
        available.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(available);
        available.setBounds(260, 209, 570, 54);
        borrowed.setText("Borrowed     0");
        borrowed.setHorizontalAlignment(0);
        borrowed.setBackground(new java.awt.Color(0xffe5ab));
        borrowed.setOpaque(true);
        borrowed.setForeground(new java.awt.Color(0x102b48));
        borrowed.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(borrowed);
        borrowed.setBounds(260, 274, 570, 54);
        reserved.setText("Reserved     0");
        reserved.setHorizontalAlignment(0);
        reserved.setBackground(new java.awt.Color(0xc2e7ef));
        reserved.setOpaque(true);
        reserved.setForeground(new java.awt.Color(0x102b48));
        reserved.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(reserved);
        reserved.setBounds(260, 339, 570, 54);
        maintenance.setText("Maintenance     0");
        maintenance.setHorizontalAlignment(0);
        maintenance.setBackground(new java.awt.Color(0xe4d6fa));
        maintenance.setOpaque(true);
        maintenance.setForeground(new java.awt.Color(0x102b48));
        maintenance.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(maintenance);
        maintenance.setBounds(260, 404, 570, 54);
        overdue.setText("Overdue     0");
        overdue.setHorizontalAlignment(0);
        overdue.setBackground(new java.awt.Color(0xffcdcd));
        overdue.setOpaque(true);
        overdue.setForeground(new java.awt.Color(0x102b48));
        overdue.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(overdue);
        overdue.setBounds(260, 469, 570, 54);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(24, 551, 680, 36);
        btnRefresh.setText("Refresh");
        btnRefresh.setBackground(new java.awt.Color(0x145db7));
        btnRefresh.setForeground(new java.awt.Color(0xffffff));
        btnRefresh.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        getContentPane().add(btnRefresh);
        btnRefresh.setBounds(721, 552, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEquipmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEquipmentActionPerformed
        Controller.click(this, "Equipment");
    }//GEN-LAST:event_btnEquipmentActionPerformed

    private void btnBorrowersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBorrowersActionPerformed
        Controller.click(this, "Borrowers");
    }//GEN-LAST:event_btnBorrowersActionPerformed

    private void btnRequestsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsActionPerformed
        Controller.click(this, "Requests");
    }//GEN-LAST:event_btnRequestsActionPerformed

    private void btnIssueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIssueActionPerformed
        Controller.click(this, "Issue");
    }//GEN-LAST:event_btnIssueActionPerformed

    private void btnReturnsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReturnsActionPerformed
        Controller.click(this, "Returns");
    }//GEN-LAST:event_btnReturnsActionPerformed

    private void btnOverdueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOverdueActionPerformed
        Controller.click(this, "Overdue");
    }//GEN-LAST:event_btnOverdueActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        Controller.click(this, "Reports");
    }//GEN-LAST:event_btnReportsActionPerformed

    private void btnAccountsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccountsActionPerformed
        Controller.click(this, "Accounts");
    }//GEN-LAST:event_btnAccountsActionPerformed

    private void btnPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPasswordActionPerformed
        Controller.click(this, "Password");
    }//GEN-LAST:event_btnPasswordActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        Controller.click(this, "Logout");
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JButton btnEquipment;
    javax.swing.JButton btnBorrowers;
    javax.swing.JButton btnRequests;
    javax.swing.JButton btnIssue;
    javax.swing.JButton btnReturns;
    javax.swing.JButton btnOverdue;
    javax.swing.JButton btnReports;
    javax.swing.JButton btnAccounts;
    javax.swing.JButton btnPassword;
    javax.swing.JButton btnLogout;
    javax.swing.JLabel greeting;
    javax.swing.JLabel total;
    javax.swing.JLabel available;
    javax.swing.JLabel borrowed;
    javax.swing.JLabel reserved;
    javax.swing.JLabel maintenance;
    javax.swing.JLabel overdue;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
