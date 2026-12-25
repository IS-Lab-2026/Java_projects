package com.mycompany.tailoringmanagement;
import javax.swing.*;
import java.time.*;
import java.math.*;
public class Production extends JFrame {
    private final BusinessDAO dao = new BusinessDAO();
    private boolean loading;
    private void refreshOrders() { loading=true; try { var old=(ModuleData.OrderChoice)orders.getSelectedItem(); orders.removeAllItems(); for(var o:ModuleData.orders()) { orders.addItem(o); if(old!=null && old.id()==o.id()) orders.setSelectedItem(o); } } catch(Exception e){ModuleData.error(this,e);} finally {loading=false;} refreshDetails(); }
    private ModuleData.OrderChoice selected(){var o=(ModuleData.OrderChoice)orders.getSelectedItem(); if(o==null)throw new IllegalArgumentException("Select an order first."); return o;}
    public Production(){initComponents();orders.addActionListener(e->{if(!loading)refreshDetails();});refreshOrders();Theme.apply(this);setLocationRelativeTo(null);}
    private void refreshDetails(){try{var o=(ModuleData.OrderChoice)orders.getSelectedItem();status.removeAllItems();current.setText(o==null?"No orders available":"Current status: "+o.status());if(o!=null){var stages=java.util.List.of("Pending","Cutting","Sewing","Finishing","Ready","Delivered");int i=stages.indexOf(o.status());if(i>=0&&i<5)status.addItem(stages.get(i+1));if(i==0&&o.paid().signum()==0)status.addItem("Cancelled");}save.setEnabled(status.getItemCount()>0);table.setModel(ModuleData.history(false,o==null?0:o.id()));}catch(Exception e){ModuleData.error(this,e);}}

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        title = new javax.swing.JLabel();
        title.setText("Production Management");
        labelOrder = new javax.swing.JLabel();
        labelOrder.setText("Select order");
        orders = new javax.swing.JComboBox();
        current = new javax.swing.JLabel();
        current.setText("Current status");
        labelStatus = new javax.swing.JLabel();
        labelStatus.setText("Next status");
        status = new javax.swing.JComboBox();
        labelNotes = new javax.swing.JLabel();
        labelNotes.setText("Notes");
        notes = new javax.swing.JTextField();
        save = new javax.swing.JButton();
        save.setText("Update status");
        save.addActionListener(evt -> saveActionPerformed(evt));
        clear = new javax.swing.JButton();
        clear.setText("Clear notes");
        clear.addActionListener(evt -> clearActionPerformed(evt));
        refresh = new javax.swing.JButton();
        refresh.setText("Refresh");
        refresh.addActionListener(evt -> refreshActionPerformed(evt));
        back = new javax.swing.JButton();
        back.setText("Back");
        back.addActionListener(evt -> backActionPerformed(evt));
        scroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable(); scroll.setViewportView(table);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); setTitle("Tailoring Management - Production");
        GroupLayout layout = new GroupLayout(getContentPane()); getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(labelOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(current, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(labelStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(status, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(labelNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(notes, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(clear, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(refresh, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(back, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 692, Short.MAX_VALUE))).addGap(20)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(current, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(status, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(notes, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(clear, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(refresh, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(back, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 220, Short.MAX_VALUE)).addGap(20)));
        pack();
    }// </editor-fold>//GEN-END:initComponents
    private void saveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveActionPerformed
        try{if(status.getSelectedItem()==null)throw new IllegalArgumentException("No further status available."); dao.status(selected().id(),(String)status.getSelectedItem(),notes.getText().trim()); notes.setText("");refreshOrders();JOptionPane.showMessageDialog(this,"Status updated.");}catch(Exception e){ModuleData.error(this,e);}
    }//GEN-LAST:event_saveActionPerformed
    private void clearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearActionPerformed
        notes.setText("");
    }//GEN-LAST:event_clearActionPerformed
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
    private javax.swing.JLabel current;
    private javax.swing.JLabel labelStatus;
    private javax.swing.JComboBox status;
    private javax.swing.JLabel labelNotes;
    private javax.swing.JTextField notes;
    private javax.swing.JButton save;
    private javax.swing.JButton clear;
    private javax.swing.JButton refresh;
    private javax.swing.JButton back;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
