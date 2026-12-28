package celts;

public class AccountsFrame extends javax.swing.JFrame {
    public AccountsFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");
        search.setName("search");
        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lblsearch = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        table = new javax.swing.JTable();
        scroll = new javax.swing.JScrollPane();
        btnRegister = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Student Accounts");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(976, 579));
        getContentPane().setLayout(null);
        heading.setText("   Student Accounts");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 960, 56);
        lblsearch.setText("Search");
        lblsearch.setForeground(new java.awt.Color(0x102b48));
        lblsearch.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblsearch);
        lblsearch.setBounds(24, 77, 77, 32);
        search.setForeground(new java.awt.Color(0x102b48));
        search.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(search);
        search.setBounds(104, 77, 670, 34);
        btnSearch.setText("Search");
        btnSearch.setBackground(new java.awt.Color(0x145db7));
        btnSearch.setForeground(new java.awt.Color(0xffffff));
        btnSearch.setFont(new java.awt.Font("Dialog", 1, 15));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        getContentPane().add(btnSearch);
        btnSearch.setBounds(790, 77, 146, 34);
        table.setForeground(new java.awt.Color(0x102b48));
        table.setFont(new java.awt.Font("Dialog", 0, 15));
        scroll.setViewportView(table);
        getContentPane().add(scroll);
        scroll.setBounds(24, 130, 912, 288);
        btnRegister.setText("Add Student");
        btnRegister.setBackground(new java.awt.Color(0x145db7));
        btnRegister.setForeground(new java.awt.Color(0xffffff));
        btnRegister.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegister);
        btnRegister.setBounds(24, 427, 451, 40);
        btnReset.setText("Reset Password");
        btnReset.setBackground(new java.awt.Color(0x145db7));
        btnReset.setForeground(new java.awt.Color(0xffffff));
        btnReset.setFont(new java.awt.Font("Dialog", 1, 15));
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });
        getContentPane().add(btnReset);
        btnReset.setBounds(485, 427, 451, 40);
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
        btnBack.setBounds(24, 487, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 486, 655, 36);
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
        btnRefresh.setBounds(821, 487, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        Controller.click(this, "Search");
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        Controller.click(this, "Register");
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        Controller.click(this, "Reset");
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        Controller.click(this, "Back");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel lblsearch;
    javax.swing.JTextField search;
    javax.swing.JButton btnSearch;
    javax.swing.JTable table;
    javax.swing.JScrollPane scroll;
    javax.swing.JButton btnRegister;
    javax.swing.JButton btnReset;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
