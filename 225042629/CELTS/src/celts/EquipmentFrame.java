package celts;

public class EquipmentFrame extends javax.swing.JFrame {
    public EquipmentFrame() {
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
        lblcode = new javax.swing.JLabel();
        code = new javax.swing.JTextField();
        lblitem = new javax.swing.JLabel();
        item = new javax.swing.JTextField();
        lblcategory = new javax.swing.JLabel();
        category = new javax.swing.JTextField();
        lblcondition = new javax.swing.JLabel();
        condition = new javax.swing.JTextField();
        maintenance = new javax.swing.JCheckBox();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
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
        setTitle("CELTS - Equipment");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(936, 629));
        getContentPane().setLayout(null);
        heading.setText("   Equipment");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 920, 56);
        lblcode.setText("Item code");
        lblcode.setForeground(new java.awt.Color(0x102b48));
        lblcode.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblcode);
        lblcode.setBounds(24, 74, 147, 32);
        code.setForeground(new java.awt.Color(0x102b48));
        code.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(code);
        code.setBounds(174, 74, 275, 34);
        lblitem.setText("Item name");
        lblitem.setForeground(new java.awt.Color(0x102b48));
        lblitem.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblitem);
        lblitem.setBounds(471, 74, 147, 32);
        item.setForeground(new java.awt.Color(0x102b48));
        item.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(item);
        item.setBounds(621, 74, 275, 34);
        lblcategory.setText("Category");
        lblcategory.setForeground(new java.awt.Color(0x102b48));
        lblcategory.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblcategory);
        lblcategory.setBounds(24, 118, 147, 32);
        category.setForeground(new java.awt.Color(0x102b48));
        category.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(category);
        category.setBounds(174, 118, 275, 34);
        lblcondition.setText("Condition");
        lblcondition.setForeground(new java.awt.Color(0x102b48));
        lblcondition.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblcondition);
        lblcondition.setBounds(471, 118, 147, 32);
        condition.setForeground(new java.awt.Color(0x102b48));
        condition.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(condition);
        condition.setBounds(621, 118, 275, 34);
        maintenance.setText("Under maintenance");
        maintenance.setBackground(new java.awt.Color(0xdeeeff));
        maintenance.setForeground(new java.awt.Color(0x102b48));
        maintenance.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(maintenance);
        maintenance.setBounds(24, 163, 380, 33);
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
        btnDelete.setText("Delete");
        btnDelete.setBackground(new java.awt.Color(0xba3340));
        btnDelete.setForeground(new java.awt.Color(0xffffff));
        btnDelete.setFont(new java.awt.Font("Dialog", 1, 15));
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        getContentPane().add(btnDelete);
        btnDelete.setBounds(464, 210, 210, 40);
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

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        Controller.click(this, "Delete");
    }//GEN-LAST:event_btnDeleteActionPerformed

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
    javax.swing.JLabel lblcode;
    javax.swing.JTextField code;
    javax.swing.JLabel lblitem;
    javax.swing.JTextField item;
    javax.swing.JLabel lblcategory;
    javax.swing.JTextField category;
    javax.swing.JLabel lblcondition;
    javax.swing.JTextField condition;
    javax.swing.JCheckBox maintenance;
    javax.swing.JButton btnSave;
    javax.swing.JButton btnUpdate;
    javax.swing.JButton btnDelete;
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
