package com.mycompany.tailoringmanagement;
import javax.swing.*;
import java.time.*;
import java.math.*;
public class Payment extends JFrame {
    private final BusinessDAO dao = new BusinessDAO();
    private boolean loading;
    private void refreshOrders() { loading=true; try { var old=(ModuleData.OrderChoice)orders.getSelectedItem(); orders.removeAllItems(); for(var o:ModuleData.orders()) { orders.addItem(o); if(old!=null && old.id()==o.id()) orders.setSelectedItem(o); } } catch(Exception e){ModuleData.error(this,e);} finally {loading=false;} refreshDetails(); }
    private ModuleData.OrderChoice selected(){var o=(ModuleData.OrderChoice)orders.getSelectedItem(); if(o==null)throw new IllegalArgumentException("Select an order first."); return o;}
    public Payment(){initComponents(); for(String m:new String[]{"Cash","Mobile Money","Bank Transfer"})method.addItem(m); orders.addActionListener(e->{if(!loading)refreshDetails();}); refreshOrders(); Theme.apply(this); setLocationRelativeTo(null);}
    private void refreshDetails(){try{var o=(ModuleData.OrderChoice)orders.getSelectedItem(); save.setEnabled(o!=null&&!o.status().equals("Cancelled")&&o.balance().signum()>0); summary.setText(o==null?"No orders available":"Total: "+o.total()+" RWF | Paid: "+o.paid()+" RWF | Balance: "+o.balance()+" RWF"); table.setModel(ModuleData.history(true,o==null?0:o.id()));}catch(Exception e){ModuleData.error(this,e);}}

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        title = new javax.swing.JLabel();
        title.setText("Payment Management");
        labelOrder = new javax.swing.JLabel();
        labelOrder.setText("Select order");
        orders = new javax.swing.JComboBox();
        summary = new javax.swing.JLabel();
        summary.setText("Select an order to view balance");
        labelAmount = new javax.swing.JLabel();
        labelAmount.setText("Amount (RWF)");
        amount = new javax.swing.JTextField();
        labelMethod = new javax.swing.JLabel();
        labelMethod.setText("Payment method");
        method = new javax.swing.JComboBox();
        save = new javax.swing.JButton();
        save.setText("Save payment");
        save.addActionListener(evt -> saveActionPerformed(evt));
        receipt = new javax.swing.JButton();
        receipt.setText("Print receipt");
        receipt.addActionListener(evt -> receiptActionPerformed(evt));
        refresh = new javax.swing.JButton();
        refresh.setText("Refresh");
        refresh.addActionListener(evt -> refreshActionPerformed(evt));
        back = new javax.swing.JButton();
        back.setText("Back");
        back.addActionListener(evt -> backActionPerformed(evt));
        scroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable(); scroll.setViewportView(table);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); setTitle("Tailoring Management - Payment");
        GroupLayout layout = new GroupLayout(getContentPane()); getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(labelOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(summary, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(labelAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(amount, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(labelMethod, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(method, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(receipt, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(refresh, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(back, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 692, Short.MAX_VALUE))).addGap(20)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(summary, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(amount, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelMethod, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(method, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(receipt, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(refresh, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(back, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 220, Short.MAX_VALUE)).addGap(20)));
        pack();
    }// </editor-fold>//GEN-END:initComponents
    private void saveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveActionPerformed
        try { var r=dao.pay(selected().id(),Money.parse(amount.getText()),(String)method.getSelectedItem()); amount.setText(""); refreshOrders(); JOptionPane.showMessageDialog(this,"Payment saved. Receipt #"+r.id()); }catch(Exception e){ModuleData.error(this,e);}
    }//GEN-LAST:event_saveActionPerformed
    private void receiptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_receiptActionPerformed
        try { int row=table.getSelectedRow(); if(row<0)throw new IllegalArgumentException("Select a payment from the history."); ModuleData.receipt(this,((Number)table.getValueAt(row,0)).intValue()); }catch(Exception e){ModuleData.error(this,e);}
    }//GEN-LAST:event_receiptActionPerformed
    private void refreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshActionPerformed
        refreshOrders();
    }//GEN-LAST:event_refreshActionPerformed
    private void backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backActionPerformed
        new Dashboard().setVisible(true); dispose();
    }//GEN-LAST:event_backActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel labelOrder;
    private javax.swing.JComboBox orders;
    private javax.swing.JLabel summary;
    private javax.swing.JLabel labelAmount;
    private javax.swing.JTextField amount;
    private javax.swing.JLabel labelMethod;
    private javax.swing.JComboBox method;
    private javax.swing.JButton save;
    private javax.swing.JButton receipt;
    private javax.swing.JButton refresh;
    private javax.swing.JButton back;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
