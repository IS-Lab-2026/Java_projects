package celts;

public class RegisterFrame extends javax.swing.JFrame {
    public RegisterFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdcf8eb));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lblreg = new javax.swing.JLabel();
        reg = new javax.swing.JTextField();
        lblfull = new javax.swing.JLabel();
        full = new javax.swing.JTextField();
        lbldept = new javax.swing.JLabel();
        dept = new javax.swing.JTextField();
        lblphone = new javax.swing.JLabel();
        phone = new javax.swing.JTextField();
        lblpass = new javax.swing.JLabel();
        pass = new javax.swing.JPasswordField();
        lblrepeat = new javax.swing.JLabel();
        repeat = new javax.swing.JPasswordField();
        hint = new javax.swing.JLabel();
        btnCreate = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Student Registration");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(656, 564));
        getContentPane().setLayout(null);
        heading.setText("   Student Registration");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 640, 56);
        lblreg.setText("Registration number");
        lblreg.setForeground(new java.awt.Color(0x102b48));
        lblreg.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblreg);
        lblreg.setBounds(36, 81, 202, 32);
        reg.setForeground(new java.awt.Color(0x102b48));
        reg.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(reg);
        reg.setBounds(241, 81, 363, 34);
        lblfull.setText("Full name");
        lblfull.setForeground(new java.awt.Color(0x102b48));
        lblfull.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblfull);
        lblfull.setBounds(36, 128, 202, 32);
        full.setForeground(new java.awt.Color(0x102b48));
        full.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(full);
        full.setBounds(241, 128, 363, 34);
        lbldept.setText("Department");
        lbldept.setForeground(new java.awt.Color(0x102b48));
        lbldept.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lbldept);
        lbldept.setBounds(36, 175, 202, 32);
        dept.setForeground(new java.awt.Color(0x102b48));
        dept.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(dept);
        dept.setBounds(241, 175, 363, 34);
        lblphone.setText("Telephone number");
        lblphone.setForeground(new java.awt.Color(0x102b48));
        lblphone.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblphone);
        lblphone.setBounds(36, 222, 202, 32);
        phone.setForeground(new java.awt.Color(0x102b48));
        phone.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(phone);
        phone.setBounds(241, 222, 363, 34);
        lblpass.setText("Password");
        lblpass.setForeground(new java.awt.Color(0x102b48));
        lblpass.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblpass);
        lblpass.setBounds(36, 269, 202, 32);
        pass.setForeground(new java.awt.Color(0x102b48));
        pass.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(pass);
        pass.setBounds(241, 269, 363, 34);
        lblrepeat.setText("Confirm password");
        lblrepeat.setForeground(new java.awt.Color(0x102b48));
        lblrepeat.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblrepeat);
        lblrepeat.setBounds(36, 316, 202, 32);
        repeat.setForeground(new java.awt.Color(0x102b48));
        repeat.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(repeat);
        repeat.setBounds(241, 316, 363, 34);
        hint.setText("Use your registration number to sign in. Password: 8+ characters.");
        hint.setForeground(new java.awt.Color(0x102b48));
        hint.setFont(new java.awt.Font("Dialog", 1, 14));
        getContentPane().add(hint);
        hint.setBounds(36, 366, 584, 32);
        btnCreate.setText("Create Account");
        btnCreate.setBackground(new java.awt.Color(0x00675c));
        btnCreate.setForeground(new java.awt.Color(0xffffff));
        btnCreate.setFont(new java.awt.Font("Dialog", 1, 15));
        btnCreate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateActionPerformed(evt);
            }
        });
        getContentPane().add(btnCreate);
        btnCreate.setBounds(36, 410, 568, 40);
        btnBack.setText("Back");
        btnBack.setBackground(new java.awt.Color(0x102e59));
        btnBack.setForeground(new java.awt.Color(0xffffff));
        btnBack.setFont(new java.awt.Font("Dialog", 1, 15));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        getContentPane().add(btnBack);
        btnBack.setBounds(24, 472, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 471, 335, 36);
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
        btnRefresh.setBounds(501, 472, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
        Controller.click(this, "Create");
    }//GEN-LAST:event_btnCreateActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        Controller.click(this, "Back");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel lblreg;
    javax.swing.JTextField reg;
    javax.swing.JLabel lblfull;
    javax.swing.JTextField full;
    javax.swing.JLabel lbldept;
    javax.swing.JTextField dept;
    javax.swing.JLabel lblphone;
    javax.swing.JTextField phone;
    javax.swing.JLabel lblpass;
    javax.swing.JPasswordField pass;
    javax.swing.JLabel lblrepeat;
    javax.swing.JPasswordField repeat;
    javax.swing.JLabel hint;
    javax.swing.JButton btnCreate;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
