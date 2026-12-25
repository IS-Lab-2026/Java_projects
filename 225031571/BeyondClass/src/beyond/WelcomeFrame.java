package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(780,465));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        lblFooter.setEnabled(false); checkConnection();
    }

    private void checkConnection() {
        try {
            query("SELECT user_id FROM users LIMIT 1");
            lblDatabase.setText("Database Connected");
            lblDatabase.setForeground(new java.awt.Color(0,119,46));
        } catch(Exception ex) {
            lblDatabase.setText("Disconnected — check XAMPP and import SQL");
            lblDatabase.setForeground(java.awt.Color.RED.darker());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnLoginasAdmin = new javax.swing.JButton();
        btnLoginasUser = new javax.swing.JButton();
        btnRegister = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        lblDatabase = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        lblFooter = new javax.swing.JLabel();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(796,504));
        getContentPane().setLayout(null);
        lblHeader.setText("   Welcome");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 780, 60);

        lblTitle.setText("Beyond Class");
        lblTitle.setForeground(new java.awt.Color(15, 40, 80));
        lblTitle.setHorizontalAlignment(0);
        lblTitle.setFont(new java.awt.Font("Dialog", 1, 56));
        getContentPane().add(lblTitle);
        lblTitle.setBounds(0, 102, 780, 86);

        lblSubtitle.setText("Justice, Protection & Youth Empowerment");
        lblSubtitle.setHorizontalAlignment(0);
        lblSubtitle.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(lblSubtitle);
        lblSubtitle.setBounds(0, 192, 780, 46);

        btnLoginasAdmin.setText("Login as Admin");
        btnLoginasAdmin.setBackground(new java.awt.Color(0, 128, 128));
        btnLoginasAdmin.setForeground(new java.awt.Color(255, 255, 255));
        btnLoginasAdmin.setOpaque(true);
        btnLoginasAdmin.setFocusPainted(false);
        btnLoginasAdmin.setFont(new java.awt.Font("Dialog", 1, 14));
        btnLoginasAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginasAdminActionPerformed(evt);
            }
        });
        getContentPane().add(btnLoginasAdmin);
        btnLoginasAdmin.setBounds(24, 285, 225, 44);

        btnLoginasUser.setText("Login as User");
        btnLoginasUser.setBackground(new java.awt.Color(0, 128, 128));
        btnLoginasUser.setForeground(new java.awt.Color(255, 255, 255));
        btnLoginasUser.setOpaque(true);
        btnLoginasUser.setFocusPainted(false);
        btnLoginasUser.setFont(new java.awt.Font("Dialog", 1, 14));
        btnLoginasUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginasUserActionPerformed(evt);
            }
        });
        getContentPane().add(btnLoginasUser);
        btnLoginasUser.setBounds(258, 285, 218, 44);

        btnRegister.setText("Register");
        btnRegister.setBackground(new java.awt.Color(0, 128, 128));
        btnRegister.setForeground(new java.awt.Color(255, 255, 255));
        btnRegister.setOpaque(true);
        btnRegister.setFocusPainted(false);
        btnRegister.setFont(new java.awt.Font("Dialog", 1, 14));
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegister);
        btnRegister.setBounds(485, 285, 145, 44);

        btnExit.setText("Exit");
        btnExit.setBackground(new java.awt.Color(207, 39, 59));
        btnExit.setForeground(new java.awt.Color(255, 255, 255));
        btnExit.setOpaque(true);
        btnExit.setFocusPainted(false);
        btnExit.setFont(new java.awt.Font("Dialog", 1, 14));
        btnExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExitActionPerformed(evt);
            }
        });
        getContentPane().add(btnExit);
        btnExit.setBounds(639, 285, 116, 44);

        lblDatabase.setText("Checking database...");
        lblDatabase.setFont(new java.awt.Font("Dialog", 1, 18));
        getContentPane().add(lblDatabase);
        lblDatabase.setBounds(25, 399, 520, 48);

        btnRefresh.setText("Refresh");
        btnRefresh.setBackground(new java.awt.Color(96, 104, 112));
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setOpaque(true);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setFont(new java.awt.Font("Dialog", 1, 16));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        getContentPane().add(btnRefresh);
        btnRefresh.setBounds(600, 400, 155, 43);

        lblFooter.setBackground(new java.awt.Color(237, 240, 244));
        lblFooter.setOpaque(true);
        lblFooter.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(lblFooter);
        lblFooter.setBounds(0, 382, 780, 83);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginasAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginasAdminActionPerformed
        attempt(this, () -> {
            open(this,new LoginFrame("Admin"));
        });
    }//GEN-LAST:event_btnLoginasAdminActionPerformed

    private void btnLoginasUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginasUserActionPerformed
        attempt(this, () -> {
            open(this,new LoginFrame("User"));
        });
    }//GEN-LAST:event_btnLoginasUserActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        attempt(this, () -> {
            open(this,new RegisterFrame());
        });
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        attempt(this, () -> {
            dispose();
        });
    }//GEN-LAST:event_btnExitActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        attempt(this, () -> {
            checkConnection();
        });
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JButton btnLoginasAdmin;
    private javax.swing.JButton btnLoginasUser;
    private javax.swing.JButton btnRegister;
    private javax.swing.JButton btnExit;
    private javax.swing.JLabel lblDatabase;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel lblFooter;
    // End of variables declaration//GEN-END:variables
}
