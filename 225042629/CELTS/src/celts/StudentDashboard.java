package celts;

public class StudentDashboard extends javax.swing.JFrame {
    public StudentDashboard() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdcf8eb));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        greeting = new javax.swing.JLabel();
        btnFind = new javax.swing.JButton();
        btnRequest = new javax.swing.JButton();
        loans = new javax.swing.JLabel();
        table = new javax.swing.JTable();
        scroll = new javax.swing.JScrollPane();
        btnMine = new javax.swing.JButton();
        btnPassword = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Student Dashboard");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(936, 609));
        getContentPane().setLayout(null);
        heading.setText("   Student Dashboard");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 920, 56);
        greeting.setText("Welcome");
        greeting.setForeground(new java.awt.Color(0x102b48));
        greeting.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(greeting);
        greeting.setBounds(24, 72, 870, 42);
        btnFind.setText("Find Equipment");
        btnFind.setBackground(new java.awt.Color(0x00675c));
        btnFind.setForeground(new java.awt.Color(0xffffff));
        btnFind.setFont(new java.awt.Font("Dialog", 1, 15));
        btnFind.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFindActionPerformed(evt);
            }
        });
        getContentPane().add(btnFind);
        btnFind.setBounds(24, 130, 431, 40);
        btnRequest.setText("Request Item");
        btnRequest.setBackground(new java.awt.Color(0x00675c));
        btnRequest.setForeground(new java.awt.Color(0xffffff));
        btnRequest.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestActionPerformed(evt);
            }
        });
        getContentPane().add(btnRequest);
        btnRequest.setBounds(465, 130, 431, 40);
        loans.setText("My Loans");
        loans.setForeground(new java.awt.Color(0x102b48));
        loans.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(loans);
        loans.setBounds(24, 184, 500, 38);
        table.setForeground(new java.awt.Color(0x102b48));
        table.setFont(new java.awt.Font("Dialog", 0, 15));
        scroll.setViewportView(table);
        getContentPane().add(scroll);
        scroll.setBounds(24, 230, 872, 218);
        btnMine.setText("My Requests");
        btnMine.setBackground(new java.awt.Color(0x00675c));
        btnMine.setForeground(new java.awt.Color(0xffffff));
        btnMine.setFont(new java.awt.Font("Dialog", 1, 15));
        btnMine.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMineActionPerformed(evt);
            }
        });
        getContentPane().add(btnMine);
        btnMine.setBounds(24, 458, 284, 40);
        btnPassword.setText("Change Password");
        btnPassword.setBackground(new java.awt.Color(0x00675c));
        btnPassword.setForeground(new java.awt.Color(0xffffff));
        btnPassword.setFont(new java.awt.Font("Dialog", 1, 15));
        btnPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPasswordActionPerformed(evt);
            }
        });
        getContentPane().add(btnPassword);
        btnPassword.setBounds(318, 458, 284, 40);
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
        btnLogout.setBounds(612, 458, 284, 40);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(24, 516, 740, 36);
        btnRefresh.setText("Refresh");
        btnRefresh.setBackground(new java.awt.Color(0x00675c));
        btnRefresh.setForeground(new java.awt.Color(0xffffff));
        btnRefresh.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        getContentPane().add(btnRefresh);
        btnRefresh.setBounds(781, 517, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnFindActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFindActionPerformed
        Controller.click(this, "Find");
    }//GEN-LAST:event_btnFindActionPerformed

    private void btnRequestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestActionPerformed
        Controller.click(this, "Request");
    }//GEN-LAST:event_btnRequestActionPerformed

    private void btnMineActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMineActionPerformed
        Controller.click(this, "Mine");
    }//GEN-LAST:event_btnMineActionPerformed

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
    javax.swing.JLabel greeting;
    javax.swing.JButton btnFind;
    javax.swing.JButton btnRequest;
    javax.swing.JLabel loans;
    javax.swing.JTable table;
    javax.swing.JScrollPane scroll;
    javax.swing.JButton btnMine;
    javax.swing.JButton btnPassword;
    javax.swing.JButton btnLogout;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
