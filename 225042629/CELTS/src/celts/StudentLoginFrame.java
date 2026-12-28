package celts;

public class StudentLoginFrame extends javax.swing.JFrame {
    public StudentLoginFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdcf8eb));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lbllogin = new javax.swing.JLabel();
        login = new javax.swing.JTextField();
        lblpassword = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        show = new javax.swing.JCheckBox();
        btnLogin = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Student Login");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(606, 399));
        getContentPane().setLayout(null);
        heading.setText("   Student Login");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 590, 56);
        lbllogin.setText("Registration number");
        lbllogin.setForeground(new java.awt.Color(0x102b48));
        lbllogin.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lbllogin);
        lbllogin.setBounds(42, 92, 191, 32);
        login.setForeground(new java.awt.Color(0x102b48));
        login.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(login);
        login.setBounds(236, 92, 310, 34);
        lblpassword.setText("Password");
        lblpassword.setForeground(new java.awt.Color(0x102b48));
        lblpassword.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblpassword);
        lblpassword.setBounds(42, 146, 191, 32);
        password.setForeground(new java.awt.Color(0x102b48));
        password.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(password);
        password.setBounds(236, 146, 310, 34);
        show.setText("Show password");
        show.setBackground(new java.awt.Color(0xdcf8eb));
        show.setForeground(new java.awt.Color(0x102b48));
        show.setFont(new java.awt.Font("Dialog", 0, 15));
        show.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showActionPerformed(evt);
            }
        });
        getContentPane().add(show);
        show.setBounds(236, 193, 235, 32);
        btnLogin.setText("Sign In");
        btnLogin.setBackground(new java.awt.Color(0x00675c));
        btnLogin.setForeground(new java.awt.Color(0xffffff));
        btnLogin.setFont(new java.awt.Font("Dialog", 1, 15));
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogin);
        btnLogin.setBounds(42, 244, 504, 40);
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
        btnBack.setBounds(24, 307, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 306, 285, 36);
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
        btnRefresh.setBounds(451, 307, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void showActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showActionPerformed
        Controller.click(this, "Show");
    }//GEN-LAST:event_showActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        Controller.click(this, "Login");
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        Controller.click(this, "Back");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel lbllogin;
    javax.swing.JTextField login;
    javax.swing.JLabel lblpassword;
    javax.swing.JPasswordField password;
    javax.swing.JCheckBox show;
    javax.swing.JButton btnLogin;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
