package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class LoginFrame extends JFrame {
    public LoginFrame(String role) {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(660,375));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        this.role=role;
        mask=pwdPassword.getEchoChar();
        lblHeader.setText("   "+role+" Login");
        getRootPane().setDefaultButton(btnLogin);
    }

    private final String role;
    private final char mask;

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        pwdPassword = new javax.swing.JPasswordField();
        chkShow = new javax.swing.JCheckBox();
        btnLogin = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(676,414));
        getContentPane().setLayout(null);
        lblHeader.setText("   User Login");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 660, 60);

        lblUsername.setText("Username:");
        lblUsername.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblUsername);
        lblUsername.setBounds(30, 105, 171, 36);

        txtUsername.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtUsername);
        txtUsername.setBounds(205, 105, 425, 36);

        lblPassword.setText("Password:");
        lblPassword.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblPassword);
        lblPassword.setBounds(30, 163, 171, 36);

        pwdPassword.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(pwdPassword);
        pwdPassword.setBounds(205, 163, 425, 36);

        chkShow.setText("Show Password");
        chkShow.setBackground(new java.awt.Color(255, 255, 255));
        chkShow.setOpaque(true);
        chkShow.setFont(new java.awt.Font("Dialog", 0, 15));
        chkShow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowActionPerformed(evt);
            }
        });
        getContentPane().add(chkShow);
        chkShow.setBounds(205, 213, 220, 35);

        btnLogin.setText("Login");
        btnLogin.setBackground(new java.awt.Color(0, 128, 128));
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setOpaque(true);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new java.awt.Font("Dialog", 1, 14));
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogin);
        btnLogin.setBounds(24, 295, 198, 44);

        btnClear.setText("Clear");
        btnClear.setBackground(new java.awt.Color(96, 104, 112));
        btnClear.setForeground(new java.awt.Color(255, 255, 255));
        btnClear.setOpaque(true);
        btnClear.setFocusPainted(false);
        btnClear.setFont(new java.awt.Font("Dialog", 1, 14));
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        getContentPane().add(btnClear);
        btnClear.setBounds(231, 295, 198, 44);

        btnBack.setText("Back");
        btnBack.setBackground(new java.awt.Color(96, 104, 112));
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setOpaque(true);
        btnBack.setFocusPainted(false);
        btnBack.setFont(new java.awt.Font("Dialog", 1, 14));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        getContentPane().add(btnBack);
        btnBack.setBounds(438, 295, 198, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void chkShowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowActionPerformed
        attempt(this, () -> {
            pwdPassword.setEchoChar(chkShow.isSelected() ? (char)0 : mask);
        });
    }//GEN-LAST:event_chkShowActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        attempt(this, () -> {
            User user=User.login(required(txtUsername.getText()),new String(pwdPassword.getPassword()),role);
            open(this,role.equals("Admin") ? new AdminDashboard(user) : new UserDashboard(user));
        });
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        attempt(this, () -> {
            txtUsername.setText(""); pwdPassword.setText(""); txtUsername.requestFocus();
        });
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        attempt(this, () -> {
            open(this,new WelcomeFrame());
        });
    }//GEN-LAST:event_btnBackActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JCheckBox chkShow;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnBack;
    // End of variables declaration//GEN-END:variables
}
