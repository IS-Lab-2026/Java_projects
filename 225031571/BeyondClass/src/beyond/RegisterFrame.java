package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class RegisterFrame extends JFrame {
    public RegisterFrame() {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(690,485));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        
    }



    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblPhone = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        lblDistrict = new javax.swing.JLabel();
        txtDistrict = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        pwdPassword = new javax.swing.JPasswordField();
        lblConfirm = new javax.swing.JLabel();
        pwdConfirm = new javax.swing.JPasswordField();
        btnRegister = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(706,524));
        getContentPane().setLayout(null);
        lblHeader.setText("   Register");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 690, 60);

        lblName.setText("Full Name:");
        lblName.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblName);
        lblName.setBounds(30, 87, 191, 36);

        txtName.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtName);
        txtName.setBounds(225, 87, 435, 36);

        lblPhone.setText("Phone Number:");
        lblPhone.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblPhone);
        lblPhone.setBounds(30, 137, 191, 36);

        txtPhone.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtPhone);
        txtPhone.setBounds(225, 137, 435, 36);

        lblDistrict.setText("District:");
        lblDistrict.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblDistrict);
        lblDistrict.setBounds(30, 187, 191, 36);

        txtDistrict.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtDistrict);
        txtDistrict.setBounds(225, 187, 435, 36);

        lblUsername.setText("Username:");
        lblUsername.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblUsername);
        lblUsername.setBounds(30, 237, 191, 36);

        txtUsername.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtUsername);
        txtUsername.setBounds(225, 237, 435, 36);

        lblPassword.setText("Password:");
        lblPassword.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblPassword);
        lblPassword.setBounds(30, 287, 191, 36);

        pwdPassword.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(pwdPassword);
        pwdPassword.setBounds(225, 287, 435, 36);

        lblConfirm.setText("Confirm Password:");
        lblConfirm.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblConfirm);
        lblConfirm.setBounds(30, 337, 191, 36);

        pwdConfirm.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(pwdConfirm);
        pwdConfirm.setBounds(225, 337, 435, 36);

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
        btnRegister.setBounds(24, 410, 208, 44);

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
        btnClear.setBounds(241, 410, 208, 44);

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
        btnBack.setBounds(458, 410, 208, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        attempt(this, () -> {
            String password=new String(pwdPassword.getPassword());
            if(!password.equals(new String(pwdConfirm.getPassword()))) throw new Exception("Passwords do not match.");
            User.register(required(txtName.getText()),phone(txtPhone.getText()),required(txtDistrict.getText()),required(txtUsername.getText()),password);
            JOptionPane.showMessageDialog(this,"Account created. Log in as User.");
            open(this,new LoginFrame("User"));
        });
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        attempt(this, () -> {
            txtName.setText(""); txtPhone.setText(""); txtDistrict.setText("");
            txtUsername.setText(""); pwdPassword.setText(""); pwdConfirm.setText("");
        });
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        attempt(this, () -> {
            open(this,new WelcomeFrame());
        });
    }//GEN-LAST:event_btnBackActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblName;
    private javax.swing.JTextField txtName;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JLabel lblDistrict;
    private javax.swing.JTextField txtDistrict;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JLabel lblConfirm;
    private javax.swing.JPasswordField pwdConfirm;
    private javax.swing.JButton btnRegister;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnBack;
    // End of variables declaration//GEN-END:variables
}
