package celts;

public class WelcomeFrame extends javax.swing.JFrame {
    public WelcomeFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        titleLabel = new javax.swing.JLabel();
        subTitle = new javax.swing.JLabel();
        hint = new javax.swing.JLabel();
        btnAdmin = new javax.swing.JButton();
        btnStudent = new javax.swing.JButton();
        btnRegister = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - CELTS  /  Welcome");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(656, 539));
        getContentPane().setLayout(null);
        heading.setText("   CELTS  /  Welcome");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 640, 56);
        titleLabel.setText("Campus Equipment");
        titleLabel.setHorizontalAlignment(0);
        titleLabel.setForeground(new java.awt.Color(0x102b48));
        titleLabel.setFont(new java.awt.Font("Dialog", 1, 29));
        getContentPane().add(titleLabel);
        titleLabel.setBounds(0, 78, 640, 40);
        subTitle.setText("Lending and Tracking System");
        subTitle.setHorizontalAlignment(0);
        subTitle.setForeground(new java.awt.Color(0x102b48));
        subTitle.setFont(new java.awt.Font("Dialog", 1, 29));
        getContentPane().add(subTitle);
        subTitle.setBounds(0, 118, 640, 40);
        hint.setText("Choose your account");
        hint.setHorizontalAlignment(0);
        hint.setForeground(new java.awt.Color(0x102b48));
        hint.setFont(new java.awt.Font("Dialog", 1, 17));
        getContentPane().add(hint);
        hint.setBounds(0, 164, 640, 36);
        btnAdmin.setText("Login as Admin");
        btnAdmin.setBackground(new java.awt.Color(0x145db7));
        btnAdmin.setForeground(new java.awt.Color(0xffffff));
        btnAdmin.setFont(new java.awt.Font("Dialog", 1, 15));
        btnAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdminActionPerformed(evt);
            }
        });
        getContentPane().add(btnAdmin);
        btnAdmin.setBounds(80, 215, 480, 45);
        btnStudent.setText("Login as Student");
        btnStudent.setBackground(new java.awt.Color(0x00675c));
        btnStudent.setForeground(new java.awt.Color(0xffffff));
        btnStudent.setFont(new java.awt.Font("Dialog", 1, 15));
        btnStudent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStudentActionPerformed(evt);
            }
        });
        getContentPane().add(btnStudent);
        btnStudent.setBounds(80, 269, 480, 45);
        btnRegister.setText("Register as Student");
        btnRegister.setBackground(new java.awt.Color(0x008076));
        btnRegister.setForeground(new java.awt.Color(0xffffff));
        btnRegister.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegister);
        btnRegister.setBounds(80, 323, 480, 45);
        btnExit.setText("Exit");
        btnExit.setBackground(new java.awt.Color(0xba3340));
        btnExit.setForeground(new java.awt.Color(0xffffff));
        btnExit.setFont(new java.awt.Font("Dialog", 1, 15));
        btnExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExitActionPerformed(evt);
            }
        });
        getContentPane().add(btnExit);
        btnExit.setBounds(80, 377, 480, 45);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(24, 446, 460, 36);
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
        btnRefresh.setBounds(501, 447, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminActionPerformed
        Controller.click(this, "Admin");
    }//GEN-LAST:event_btnAdminActionPerformed

    private void btnStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStudentActionPerformed
        Controller.click(this, "Student");
    }//GEN-LAST:event_btnStudentActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        Controller.click(this, "Register");
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        Controller.click(this, "Exit");
    }//GEN-LAST:event_btnExitActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel titleLabel;
    javax.swing.JLabel subTitle;
    javax.swing.JLabel hint;
    javax.swing.JButton btnAdmin;
    javax.swing.JButton btnStudent;
    javax.swing.JButton btnRegister;
    javax.swing.JButton btnExit;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
