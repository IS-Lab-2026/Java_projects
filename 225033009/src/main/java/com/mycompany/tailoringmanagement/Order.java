package com.mycompany.tailoringmanagement;
import java.math.*;
import java.time.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class Order extends JFrame {
 public Order(){initComponents(); Theme.apply(this); setup(); refresh(); setLocationRelativeTo(null);}
 @SuppressWarnings("unchecked")
 // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
 private void initComponents(){
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Order Management");
        lblCustomer = new javax.swing.JLabel();
        lblCustomer.setText("Customer");
        cmbCustomer = new javax.swing.JComboBox<>();
        lblMeasurement = new javax.swing.JLabel();
        lblMeasurement.setText("Measurement");
        cmbMeasurement = new javax.swing.JComboBox<>();
        lblGarment = new javax.swing.JLabel();
        lblGarment.setText("Garment type");
        txtGarment = new javax.swing.JTextField();
        lblFabric = new javax.swing.JLabel();
        lblFabric.setText("Fabric");
        txtFabric = new javax.swing.JTextField();
        lblQty = new javax.swing.JLabel();
        lblQty.setText("Quantity");
        txtQty = new javax.swing.JTextField();
        lblPrice = new javax.swing.JLabel();
        lblPrice.setText("Unit price (RWF)");
        txtPrice = new javax.swing.JTextField();
        btnCalculate = new javax.swing.JButton();
        btnCalculate.setText("Calculate");
        btnCalculate.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnCalculateActionPerformed(evt); } });
        lblTotal = new javax.swing.JLabel();
        lblTotal.setText("Total: 0 RWF");
        lblDate = new javax.swing.JLabel();
        lblDate.setText("Order date");
        txtDate = new javax.swing.JTextField();
        lblDelivery = new javax.swing.JLabel();
        lblDelivery.setText("Delivery (YYYY-MM-DD)");
        txtDelivery = new javax.swing.JTextField();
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
        scrollOrders = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        scrollOrders.setViewportView(tblOrders);
 setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
 setTitle("Tailoring Management - Orders");
 javax.swing.GroupLayout layout=new javax.swing.GroupLayout(getContentPane());getContentPane().setLayout(layout);
 layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 900, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 763, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblMeasurement, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(cmbMeasurement, javax.swing.GroupLayout.PREFERRED_SIZE, 763, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblGarment, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtGarment, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lblFabric, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtFabric, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblQty, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lblPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnCalculate, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(lblDelivery, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtDelivery, javax.swing.GroupLayout.PREFERRED_SIZE, 277, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 763, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(scrollOrders, javax.swing.GroupLayout.PREFERRED_SIZE, 900, javax.swing.GroupLayout.PREFERRED_SIZE))).addGap(20)));
 layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblMeasurement, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(cmbMeasurement, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblGarment, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtGarment, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblFabric, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtFabric, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblQty, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnCalculate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblDelivery, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtDelivery, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(8).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(scrollOrders, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(20)));
 pack();
 }// </editor-fold>//GEN-END:initComponents
 private final OrderDAO dao=new OrderDAO();
 private java.util.List<CustomerModel> customers=new ArrayList<>();
 private java.util.List<MeasurementModel> measurements=new ArrayList<>();
 private java.util.List<OrderModel> records=new ArrayList<>();
 private OrderModel selected;
 private boolean loading;
 private void message(String s){JOptionPane.showMessageDialog(this,s);}
 private void setup(){
 tblOrders.setModel(new DefaultTableModel(new Object[]{"ID","Customer","Garment","Fabric","Qty","Total RWF","Order date","Delivery","Status","Measurement ID"},0){public boolean isCellEditable(int r,int c){return false;}});
 tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);tblOrders.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
 for(int i=0;i<10;i++)tblOrders.getColumnModel().getColumn(i).setPreferredWidth(i==1?180:105);
 cmbCustomer.addActionListener(e->{if(!loading)loadMeasurements();});
 tblOrders.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&!loading&&tblOrders.getSelectedRow()>=0)select(records.get(tblOrders.convertRowIndexToModel(tblOrders.getSelectedRow())));});
 }
 private void refresh(){try{loading=true;customers=new CustomerDAO().find("");cmbCustomer.removeAllItems();for(var c:customers)cmbCustomer.addItem(c.getName()+" | "+c.getPhone()+" (#"+c.getId()+")");}catch(Exception e){message(e.getMessage());}finally{loading=false;}loadRecords();}
 private void loadMeasurements(){cmbMeasurement.removeAllItems();cmbMeasurement.addItem("No measurement linked");measurements=new ArrayList<>();int i=cmbCustomer.getSelectedIndex();if(i<0)return;try{for(var m:new MeasurementDAO().find(""))if(m.customerId()==customers.get(i).getId()){measurements.add(m);cmbMeasurement.addItem("#"+m.id()+" | "+m.measuredAt());}}catch(Exception e){message(e.getMessage());}}
 private void clear(){loading=true;selected=null;tblOrders.clearSelection();cmbCustomer.setEnabled(true);cmbCustomer.setSelectedIndex(-1);loading=false;loadMeasurements();txtGarment.setText("");txtFabric.setText("");txtQty.setText("1");txtPrice.setText("");txtDate.setText(LocalDate.now().toString());txtDelivery.setText("");txtNotes.setText("");lblTotal.setText("Total: 0 RWF");}
 private void loadRecords(){try{var result=dao.find(txtSearch.getText().trim());clear();records=result;var t=(DefaultTableModel)tblOrders.getModel();t.setRowCount(0);for(var o:records)t.addRow(new Object[]{o.id(),o.customerName(),o.garment(),o.fabric(),o.quantity(),o.total(),o.orderDate(),o.delivery(),o.status(),o.measurementId()});}catch(Exception e){message(e.getMessage());}}
 private void select(OrderModel o){selected=o;for(int i=0;i<customers.size();i++)if(customers.get(i).getId()==o.customerId()){cmbCustomer.setSelectedIndex(i);break;}cmbCustomer.setEnabled(false);loadMeasurements();for(int i=0;i<measurements.size();i++)if(Objects.equals(measurements.get(i).id(),o.measurementId()))cmbMeasurement.setSelectedIndex(i+1);txtGarment.setText(o.garment());txtFabric.setText(o.fabric());txtQty.setText(""+o.quantity());txtPrice.setText(o.total().divide(BigDecimal.valueOf(o.quantity()),2,RoundingMode.HALF_UP).toPlainString());txtDate.setText(o.orderDate().toString());txtDelivery.setText(o.delivery()==null?"":o.delivery().toString());txtNotes.setText(o.notes());lblTotal.setText("Total: "+o.total()+" RWF");}
 private BigDecimal total(){int q=Integer.parseInt(txtQty.getText().trim());BigDecimal price=Money.parse(txtPrice.getText());if(q<=0||price.signum()<0||price.stripTrailingZeros().scale()>2)throw new IllegalArgumentException("Enter positive quantity and nonnegative price (max 2 decimals).");BigDecimal total=price.multiply(BigDecimal.valueOf(q));if(total.compareTo(new BigDecimal("9999999999.99"))>0)throw new IllegalArgumentException("Total exceeds database limit.");return total;}
 private void calculate(){try{lblTotal.setText("Total: "+total().toPlainString()+" RWF");}catch(Exception e){message("Enter a positive whole quantity and a valid price, e.g. 15,000 RWF.");}}
 private void persist(boolean update){try{if(update!=(selected!=null))throw new IllegalArgumentException(update?"Select an order first.":"Clear selection before saving.");int i=cmbCustomer.getSelectedIndex();if(i<0)throw new IllegalArgumentException("Select customer.");String garment=txtGarment.getText().trim(),fabric=txtFabric.getText().trim();if(garment.isEmpty()||garment.length()>100||fabric.length()>100)throw new IllegalArgumentException("Enter garment type and fabric (max 100 characters).");LocalDate date=LocalDate.parse(txtDate.getText().trim()),delivery=txtDelivery.getText().isBlank()?null:LocalDate.parse(txtDelivery.getText().trim());if(delivery!=null&&delivery.isBefore(date))throw new IllegalArgumentException("Delivery cannot precede order date.");int m=cmbMeasurement.getSelectedIndex();int q=Integer.parseInt(txtQty.getText().trim());BigDecimal amount=total();if(update&&q==selected.quantity()&&txtPrice.getText().trim().equals(selected.total().divide(BigDecimal.valueOf(q),2,RoundingMode.HALF_UP).toPlainString()))amount=selected.total();var o=new OrderModel(update?selected.id():0,customers.get(i).getId(),customers.get(i).getName(),garment,fabric,q,amount,date,delivery,update?selected.status():"Pending",txtNotes.getText().trim(),m>0?measurements.get(m-1).id():null);dao.save(o,update);message("Order saved.");loadRecords();}catch(Exception e){message("Cannot save: "+e.getMessage());}}
 private void delete(){if(selected==null){message("Select an order.");return;}if(JOptionPane.showConfirmDialog(this,"Delete selected order?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{dao.delete(selected.id());loadRecords();}catch(Exception e){message("Cannot delete: "+e.getMessage());}}
 private void btnCalculateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalculateActionPerformed
 calculate();
 }//GEN-LAST:event_btnCalculateActionPerformed
 private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
 persist(false);
 }//GEN-LAST:event_btnSaveActionPerformed
 private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
 persist(true);
 }//GEN-LAST:event_btnUpdateActionPerformed
 private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
 delete();
 }//GEN-LAST:event_btnDeleteActionPerformed
 private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
 clear();
 }//GEN-LAST:event_btnClearActionPerformed
 private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
 new Dashboard().setVisible(true);dispose();
 }//GEN-LAST:event_btnBackActionPerformed
 private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
 loadRecords();
 }//GEN-LAST:event_btnSearchActionPerformed
 private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
 txtSearch.setText("");refresh();
 }//GEN-LAST:event_btnRefreshActionPerformed
 // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JComboBox<String> cmbCustomer;
    private javax.swing.JLabel lblMeasurement;
    private javax.swing.JComboBox<String> cmbMeasurement;
    private javax.swing.JLabel lblGarment;
    private javax.swing.JTextField txtGarment;
    private javax.swing.JLabel lblFabric;
    private javax.swing.JTextField txtFabric;
    private javax.swing.JLabel lblQty;
    private javax.swing.JTextField txtQty;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JButton btnCalculate;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblDate;
    private javax.swing.JTextField txtDate;
    private javax.swing.JLabel lblDelivery;
    private javax.swing.JTextField txtDelivery;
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
    private javax.swing.JScrollPane scrollOrders;
    private javax.swing.JTable tblOrders;
 // End of variables declaration//GEN-END:variables
}
