package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class ManageSponsorsFrame extends JFrame {
    public ManageSponsorsFrame(User user) {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(890,550));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        if(!user.role().equals("Admin")) throw new IllegalArgumentException();
        this.user=user;
        for(String type:Request.EDUCATION) cmbType.addItem(type);
        for(String type:Request.JUSTICE) cmbType.addItem(type);
        tblSponsors.getSelectionModel().addListSelectionListener(e->{
            int row=tblSponsors.getSelectedRow();
            if(row<0 || e.getValueIsAdjusting()) return;
            var m=tblSponsors.getModel();
            txtName.setText(m.getValueAt(row,1).toString());
            cmbType.setSelectedItem(m.getValueAt(row,2));
            txtAmount.setText(m.getValueAt(row,3).toString());
            txtPhone.setText(m.getValueAt(row,4).toString());
        });
        attempt(this,()->reload(""));
    }

    private final User user;

    private void clear() {
        tblSponsors.clearSelection();
        txtName.setText(""); txtPhone.setText(""); txtAmount.setText("");
        cmbType.setSelectedIndex(0);
    }
    private void reload(String term) throws Exception {
        clear();
        showRows(tblSponsors,Sponsor.list(term));
        tblSponsors.removeColumn(tblSponsors.getColumnModel().getColumn(4));
    }
    private void save(int id) throws Exception {
        Sponsor.save(id,required(txtName.getText()),phone(txtPhone.getText()),cmbType.getSelectedItem().toString(),money(txtAmount.getText()));
        reload("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblPhone = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        lblType = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox();
        lblAmount = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        tblSponsors = new javax.swing.JTable();
        scrolltblSponsors = new javax.swing.JScrollPane();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(906,589));
        getContentPane().setLayout(null);
        lblHeader.setText("   Manage Sponsors");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 890, 60);

        lblName.setText("Full Name:");
        lblName.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblName);
        lblName.setBounds(30, 81, 236, 36);

        txtName.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtName);
        txtName.setBounds(270, 81, 590, 36);

        lblPhone.setText("Phone Number:");
        lblPhone.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblPhone);
        lblPhone.setBounds(30, 129, 236, 36);

        txtPhone.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtPhone);
        txtPhone.setBounds(270, 129, 590, 36);

        lblType.setText("Support Type:");
        lblType.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblType);
        lblType.setBounds(30, 177, 236, 36);

        cmbType.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(cmbType);
        cmbType.setBounds(270, 177, 590, 36);

        lblAmount.setText("Available Amount (RWF):");
        lblAmount.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblAmount);
        lblAmount.setBounds(30, 225, 236, 36);

        txtAmount.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtAmount);
        txtAmount.setBounds(270, 225, 590, 36);

        tblSponsors.setFont(new java.awt.Font("Dialog", 0, 16));
        scrolltblSponsors.setViewportView(tblSponsors);
        getContentPane().add(scrolltblSponsors);
        scrolltblSponsors.setBounds(25, 284, 840, 169);

        btnAdd.setText("Add");
        btnAdd.setBackground(new java.awt.Color(0, 128, 128));
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setOpaque(true);
        btnAdd.setFocusPainted(false);
        btnAdd.setFont(new java.awt.Font("Dialog", 1, 14));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        getContentPane().add(btnAdd);
        btnAdd.setBounds(24, 478, 94, 44);

        btnUpdate.setText("Update");
        btnUpdate.setBackground(new java.awt.Color(0, 128, 128));
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setOpaque(true);
        btnUpdate.setFocusPainted(false);
        btnUpdate.setFont(new java.awt.Font("Dialog", 1, 14));
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        getContentPane().add(btnUpdate);
        btnUpdate.setBounds(127, 478, 118, 44);

        btnDelete.setText("Delete");
        btnDelete.setBackground(new java.awt.Color(207, 39, 59));
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setOpaque(true);
        btnDelete.setFocusPainted(false);
        btnDelete.setFont(new java.awt.Font("Dialog", 1, 14));
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        getContentPane().add(btnDelete);
        btnDelete.setBounds(254, 478, 118, 44);

        btnSearch.setText("Search");
        btnSearch.setBackground(new java.awt.Color(0, 128, 128));
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setOpaque(true);
        btnSearch.setFocusPainted(false);
        btnSearch.setFont(new java.awt.Font("Dialog", 1, 14));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        getContentPane().add(btnSearch);
        btnSearch.setBounds(381, 478, 118, 44);

        btnRefresh.setText("Refresh");
        btnRefresh.setBackground(new java.awt.Color(96, 104, 112));
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setOpaque(true);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setFont(new java.awt.Font("Dialog", 1, 14));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        getContentPane().add(btnRefresh);
        btnRefresh.setBounds(508, 478, 118, 44);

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
        btnClear.setBounds(635, 478, 106, 44);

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
        btnBack.setBounds(750, 478, 118, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        attempt(this, () -> {
            save(0);
        });
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        attempt(this, () -> {
            save(selected(tblSponsors));
        });
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        attempt(this, () -> {
            int id=selected(tblSponsors);
            if(confirm(this,"Delete sponsor #"+id+"?")) { Sponsor.delete(id); reload(""); }
        });
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        attempt(this, () -> {
            String term=JOptionPane.showInputDialog(this,"Name, phone or support type");
            if(term!=null) reload(term.strip());
        });
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        attempt(this, () -> {
            reload("");
        });
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        attempt(this, () -> {
            clear();
        });
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        attempt(this, () -> {
            open(this,new AdminDashboard(user));
        });
    }//GEN-LAST:event_btnBackActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblName;
    private javax.swing.JTextField txtName;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JLabel lblType;
    private javax.swing.JComboBox cmbType;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTable tblSponsors;
    private javax.swing.JScrollPane scrolltblSponsors;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnBack;
    // End of variables declaration//GEN-END:variables
}
