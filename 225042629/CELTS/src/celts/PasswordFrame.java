package celts;

public class PasswordFrame extends javax.swing.JFrame {
    public PasswordFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lblcurrent = new javax.swing.JLabel();
        current = new javax.swing.JPasswordField();
        lblpass = new javax.swing.JLabel();
        pass = new javax.swing.JPasswordField();
        lblrepeat = new javax.swing.JLabel();
        repeat = new javax.swing.JPasswordField();
        btnChange = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Account Password");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(626, 429));
        getContentPane().setLayout(null);
        heading.setText("   Account Password");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 610, 56);
        lblcurrent.setText("Current password");
        lblcurrent.setForeground(new java.awt.Color(0x102b48));
        lblcurrent.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblcurrent);
        lblcurrent.setBounds(35, 85, 197, 32);
        current.setForeground(new java.awt.Color(0x102b48));
        current.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(current);
        current.setBounds(235, 85, 340, 34);
        lblpass.setText("New password");
        lblpass.setForeground(new java.awt.Color(0x102b48));
        lblpass.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblpass);
        lblpass.setBounds(35, 140, 197, 32);
        pass.setForeground(new java.awt.Color(0x102b48));
        pass.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(pass);
        pass.setBounds(235, 140, 340, 34);
        lblrepeat.setText("Confirm password");
        lblrepeat.setForeground(new java.awt.Color(0x102b48));
        lblrepeat.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblrepeat);
        lblrepeat.setBounds(35, 195, 197, 32);
        repeat.setForeground(new java.awt.Color(0x102b48));
        repeat.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(repeat);
        repeat.setBounds(235, 195, 340, 34);
        btnChange.setText("Save Password");
        btnChange.setBackground(new java.awt.Color(0x145db7));
        btnChange.setForeground(new java.awt.Color(0xffffff));
        btnChange.setFont(new java.awt.Font("Dialog", 1, 15));
        btnChange.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChangeActionPerformed(evt);
            }
        });
        getContentPane().add(btnChange);
        btnChange.setBounds(35, 264, 540, 40);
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
        btnBack.setBounds(24, 337, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 336, 305, 36);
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
        btnRefresh.setBounds(471, 337, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnChangeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangeActionPerformed
        Controller.click(this, "Change");
    }//GEN-LAST:event_btnChangeActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        Controller.click(this, "Back");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel lblcurrent;
    javax.swing.JPasswordField current;
    javax.swing.JLabel lblpass;
    javax.swing.JPasswordField pass;
    javax.swing.JLabel lblrepeat;
    javax.swing.JPasswordField repeat;
    javax.swing.JButton btnChange;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
