package celts;

public class BorrowersFrame extends javax.swing.JFrame {
    public BorrowersFrame() {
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
        lblreg = new javax.swing.JLabel();
        reg = new javax.swing.JTextField();
        lblfull = new javax.swing.JLabel();
        full = new javax.swing.JTextField();
        lbldept = new javax.swing.JLabel();
        dept = new javax.swing.JTextField();
        lblphone = new javax.swing.JLabel();
        phone = new javax.swing.JTextField();
        lblkind = new javax.swing.JLabel();
        kind = new javax.swing.JComboBox();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnRegister = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        lblsearch = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        table = new javax.swing.JTable();
        scroll = new javax.swing.JScrollPane();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Borrowers");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(936, 629));
        getContentPane().setLayout(null);
        heading.setText("   Borrowers");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 920, 56);
        lblreg.setText("ID / Registration");
        lblreg.setForeground(new java.awt.Color(0x102b48));
        lblreg.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblreg);
        lblreg.setBounds(24, 74, 147, 32);
        reg.setForeground(new java.awt.Color(0x102b48));
        reg.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(reg);
        reg.setBounds(174, 74, 275, 34);
        lblfull.setText("Full name");
        lblfull.setForeground(new java.awt.Color(0x102b48));
        lblfull.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblfull);
        lblfull.setBounds(471, 74, 147, 32);
        full.setForeground(new java.awt.Color(0x102b48));
        full.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(full);
        full.setBounds(621, 74, 275, 34);
        lbldept.setText("Department");
        lbldept.setForeground(new java.awt.Color(0x102b48));
        lbldept.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lbldept);
        lbldept.setBounds(24, 118, 147, 32);
        dept.setForeground(new java.awt.Color(0x102b48));
        dept.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(dept);
        dept.setBounds(174, 118, 275, 34);
        lblphone.setText("Telephone");
        lblphone.setForeground(new java.awt.Color(0x102b48));
        lblphone.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblphone);
        lblphone.setBounds(471, 118, 147, 32);
        phone.setForeground(new java.awt.Color(0x102b48));
        phone.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(phone);
        phone.setBounds(621, 118, 275, 34);
        lblkind.setText("Borrower type");
        lblkind.setForeground(new java.awt.Color(0x102b48));
        lblkind.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblkind);
        lblkind.setBounds(24, 163, 147, 32);
        kind.setForeground(new java.awt.Color(0x102b48));
        kind.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(kind);
        kind.setBounds(174, 163, 278, 34);
        btnSave.setText("Save");
        btnSave.setBackground(new java.awt.Color(0x145db7));
        btnSave.setForeground(new java.awt.Color(0xffffff));
        btnSave.setFont(new java.awt.Font("Dialog", 1, 15));
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        getContentPane().add(btnSave);
        btnSave.setBounds(24, 210, 210, 40);
        btnUpdate.setText("Update");
        btnUpdate.setBackground(new java.awt.Color(0x145db7));
        btnUpdate.setForeground(new java.awt.Color(0xffffff));
        btnUpdate.setFont(new java.awt.Font("Dialog", 1, 15));
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        getContentPane().add(btnUpdate);
        btnUpdate.setBounds(244, 210, 210, 40);
        btnRegister.setText("Register Student");
        btnRegister.setBackground(new java.awt.Color(0x145db7));
        btnRegister.setForeground(new java.awt.Color(0xffffff));
        btnRegister.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegister);
        btnRegister.setBounds(464, 210, 210, 40);
        btnClear.setText("Clear");
        btnClear.setBackground(new java.awt.Color(0x145db7));
        btnClear.setForeground(new java.awt.Color(0xffffff));
        btnClear.setFont(new java.awt.Font("Dialog", 1, 15));
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        getContentPane().add(btnClear);
        btnClear.setBounds(684, 210, 210, 40);
        lblsearch.setText("Search");
        lblsearch.setForeground(new java.awt.Color(0x102b48));
        lblsearch.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblsearch);
        lblsearch.setBounds(24, 267, 77, 32);
        search.setForeground(new java.awt.Color(0x102b48));
        search.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(search);
        search.setBounds(104, 267, 630, 34);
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
        btnSearch.setBounds(750, 267, 146, 34);
        table.setForeground(new java.awt.Color(0x102b48));
        table.setFont(new java.awt.Font("Dialog", 0, 15));
        scroll.setViewportView(table);
        getContentPane().add(scroll);
        scroll.setBounds(24, 315, 872, 205);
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
        btnBack.setBounds(24, 537, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 536, 615, 36);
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
        btnRefresh.setBounds(781, 537, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        Controller.click(this, "Save");
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        Controller.click(this, "Update");
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        Controller.click(this, "Register");
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        Controller.click(this, "Clear");
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        Controller.click(this, "Search");
    }//GEN-LAST:event_btnSearchActionPerformed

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
    javax.swing.JLabel lblkind;
    javax.swing.JComboBox kind;
    javax.swing.JButton btnSave;
    javax.swing.JButton btnUpdate;
    javax.swing.JButton btnRegister;
    javax.swing.JButton btnClear;
    javax.swing.JLabel lblsearch;
    javax.swing.JTextField search;
    javax.swing.JButton btnSearch;
    javax.swing.JTable table;
    javax.swing.JScrollPane scroll;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
