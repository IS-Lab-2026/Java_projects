package com.mycompany.tailoringmanagement;
public class Measurement extends javax.swing.JFrame {
    public Measurement(){initComponents(); Theme.apply(this);configureTable();refresh();setLocationRelativeTo(null);}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents(){
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Measurement Management (cm)");
        lblCustomer = new javax.swing.JLabel();
        lblCustomer.setText("Customer");
        cmbCustomer = new javax.swing.JComboBox<>();
        lbl0 = new javax.swing.JLabel();
        lbl0.setText("Chest");
        txt0 = new javax.swing.JTextField();
        lbl1 = new javax.swing.JLabel();
        lbl1.setText("Waist");
        txt1 = new javax.swing.JTextField();
        lbl2 = new javax.swing.JLabel();
        lbl2.setText("Hips");
        txt2 = new javax.swing.JTextField();
        lbl3 = new javax.swing.JLabel();
        lbl3.setText("Shoulder");
        txt3 = new javax.swing.JTextField();
        lbl4 = new javax.swing.JLabel();
        lbl4.setText("Sleeve length");
        txt4 = new javax.swing.JTextField();
        lbl5 = new javax.swing.JLabel();
        lbl5.setText("Garment length");
        txt5 = new javax.swing.JTextField();
        lbl6 = new javax.swing.JLabel();
        lbl6.setText("Inseam");
        txt6 = new javax.swing.JTextField();
        lbl7 = new javax.swing.JLabel();
        lbl7.setText("Neck");
        txt7 = new javax.swing.JTextField();
        lblNotes = new javax.swing.JLabel();
        lblNotes.setText("Notes");
        txtNotes = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnSave.setText("Save");
        btnSave.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnSaveActionPerformed(evt); } });
        btnUpdate = new javax.swing.JButton();
        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnUpdateActionPerformed(evt); } });
        btnDelete = new javax.swing.JButton();
        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnDeleteActionPerformed(evt); } });
        btnClear = new javax.swing.JButton();
        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnClearActionPerformed(evt); } });
        btnBack = new javax.swing.JButton();
        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnBackActionPerformed(evt); } });
        lblSearch = new javax.swing.JLabel();
        lblSearch.setText("Search name / phone");
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnSearch.setText("Search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnSearchActionPerformed(evt); } });
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); } });
        scrollMeasurements = new javax.swing.JScrollPane();
        tblMeasurements = new javax.swing.JTable();
        scrollMeasurements.setViewportView(tblMeasurements);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tailoring Management - Measurement");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 668, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lbl0, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt0, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lbl1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt1, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lbl2, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt2, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lbl3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt3, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lbl4, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt4, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lbl5, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt5, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lbl6, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt6, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lbl7, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txt7, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 668, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 366, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(scrollMeasurements, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE))).addGap(20)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lbl0, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt0, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lbl1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lbl2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lbl3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lbl4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lbl5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lbl6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lbl7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txt7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(scrollMeasurements, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(20)));
        pack();
    }// </editor-fold>//GEN-END:initComponents
    private final MeasurementDAO dao = new MeasurementDAO();
    private java.util.List<MeasurementModel> records = new java.util.ArrayList<>();
    private MeasurementModel selected;
    public static record CustomerChoice(int id,String name,String phone) {
        @Override public String toString(){return name+" | "+phone+" (#"+id+")";}
    }
    private javax.swing.JTextField[] fields(){return new javax.swing.JTextField[]{txt0,txt1,txt2,txt3,txt4,txt5,txt6,txt7};}
    private void message(String s){javax.swing.JOptionPane.showMessageDialog(this,s);}
    private void configureTable(){
        tblMeasurements.setModel(new javax.swing.table.DefaultTableModel(new Object[]{"ID","Customer","Phone","Chest","Waist","Hips","Shoulder","Sleeve","Garment","Inseam","Neck","Notes","Date"},0){@Override public boolean isCellEditable(int r,int c){return false;}});
        tblMeasurements.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblMeasurements.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblMeasurements.getSelectionModel().addListSelectionListener(e->{if(e.getValueIsAdjusting())return;int r=tblMeasurements.getSelectedRow();if(r<0)return;selected=records.get(tblMeasurements.convertRowIndexToModel(r));for(int i=0;i<cmbCustomer.getItemCount();i++)if(cmbCustomer.getItemAt(i).id()==selected.customerId()){cmbCustomer.setSelectedIndex(i);break;}cmbCustomer.setEnabled(false);var vals=selected.values();for(int i=0;i<vals.length;i++)fields()[i].setText(vals[i]==null?"":vals[i].toPlainString());txtNotes.setText(java.util.Objects.toString(selected.notes(),""));});
    }
    private void refresh(){try{clearFields();cmbCustomer.removeAllItems();for(var c:new CustomerDAO().find(""))cmbCustomer.addItem(new CustomerChoice(c.getId(),c.getName(),c.getPhone()));cmbCustomer.setSelectedIndex(-1);loadRecords();}catch(java.sql.SQLException e){message("Database error: "+e.getMessage());}}
    private void loadRecords(){try{var result=dao.find(txtSearch.getText().trim());clearFields();var model=(javax.swing.table.DefaultTableModel)tblMeasurements.getModel();model.setRowCount(0);records=result;for(var m:records)model.addRow(new Object[]{m.id(),m.customerName(),m.phone(),m.chest(),m.waist(),m.hips(),m.shoulder(),m.sleeveLength(),m.garmentLength(),m.inseam(),m.neck(),m.notes(),m.measuredAt()});}catch(java.sql.SQLException e){message("Database error: "+e.getMessage());}}
    private void clearFields(){tblMeasurements.clearSelection();selected=null;cmbCustomer.setEnabled(true);cmbCustomer.setSelectedIndex(-1);for(var f:fields())f.setText("");txtNotes.setText("");}
    private void persist(boolean update){
        if(update!=(selected!=null)){message(update?"Select a measurement first.":"Clear selection before adding a new measurement.");return;}
        var customer=(CustomerChoice)cmbCustomer.getSelectedItem();if(customer==null){message("Select a registered customer.");return;}
        var values=new java.math.BigDecimal[8];boolean any=false;
        try{for(int i=0;i<8;i++){String t=fields()[i].getText().trim();if(t.isEmpty())continue;var v=new java.math.BigDecimal(t);if(v.signum()<=0||v.compareTo(new java.math.BigDecimal("9999.99"))>0||v.stripTrailingZeros().scale()>2)throw new NumberFormatException();values[i]=v;any=true;}}catch(NumberFormatException e){message("Enter positive measurements in cm, with at most two decimal places.");return;}
        if(!any){message("Enter at least one measurement.");return;}
        try{var m=new MeasurementModel(update?selected.id():0,customer.id(),customer.name(),customer.phone(),values[0],values[1],values[2],values[3],values[4],values[5],values[6],values[7],txtNotes.getText().trim(),null);int n=update?dao.update(m):dao.save(m);message(n==1?"Measurement saved successfully.":"Record unavailable or linked to an order; create a new measurement instead.");txtSearch.setText("");loadRecords();}catch(java.sql.SQLException e){message("Database error: "+e.getMessage());}
    }
    private void deleteSelected(){if(selected==null){message("Select a measurement first.");return;}if(javax.swing.JOptionPane.showConfirmDialog(this,"Delete selected measurement?","Confirm",javax.swing.JOptionPane.YES_NO_OPTION)!=javax.swing.JOptionPane.YES_OPTION)return;try{message(dao.delete(selected.id())==1?"Measurement deleted.":"Record no longer exists.");loadRecords();}catch(java.sql.SQLIntegrityConstraintViolationException e){message("Cannot delete a measurement linked to an order.");}catch(java.sql.SQLException e){message("Database error: "+e.getMessage());}}
    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        persist(false);
    }//GEN-LAST:event_btnSaveActionPerformed
    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        persist(true);
    }//GEN-LAST:event_btnUpdateActionPerformed
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        deleteSelected();
    }//GEN-LAST:event_btnDeleteActionPerformed
    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearFields();
    }//GEN-LAST:event_btnClearActionPerformed
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        new Dashboard().setVisible(true); dispose();
    }//GEN-LAST:event_btnBackActionPerformed
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        loadRecords();
    }//GEN-LAST:event_btnSearchActionPerformed
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtSearch.setText(""); refresh();
    }//GEN-LAST:event_btnRefreshActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JComboBox<CustomerChoice> cmbCustomer;
    private javax.swing.JLabel lbl0;
    private javax.swing.JTextField txt0;
    private javax.swing.JLabel lbl1;
    private javax.swing.JTextField txt1;
    private javax.swing.JLabel lbl2;
    private javax.swing.JTextField txt2;
    private javax.swing.JLabel lbl3;
    private javax.swing.JTextField txt3;
    private javax.swing.JLabel lbl4;
    private javax.swing.JTextField txt4;
    private javax.swing.JLabel lbl5;
    private javax.swing.JTextField txt5;
    private javax.swing.JLabel lbl6;
    private javax.swing.JTextField txt6;
    private javax.swing.JLabel lbl7;
    private javax.swing.JTextField txt7;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JTextField txtNotes;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnBack;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane scrollMeasurements;
    private javax.swing.JTable tblMeasurements;
    // End of variables declaration//GEN-END:variables
}
