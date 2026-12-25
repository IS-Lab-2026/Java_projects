package com.mycompany.tailoringmanagement;
import javax.swing.*;
import java.time.*;
import java.math.*;
public class Report extends JFrame {
    public Report(){initComponents();area.setEditable(false);reset();Theme.apply(this);setLocationRelativeTo(null);}
    private void reset(){from.setText(LocalDate.now().withDayOfMonth(1).toString());to.setText(LocalDate.now().toString());}

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        title = new javax.swing.JLabel();
        title.setText("Report Management");
        labelFrom = new javax.swing.JLabel();
        labelFrom.setText("From (YYYY-MM-DD)");
        from = new javax.swing.JTextField();
        labelTo = new javax.swing.JLabel();
        labelTo.setText("To (YYYY-MM-DD)");
        to = new javax.swing.JTextField();
        save = new javax.swing.JButton();
        save.setText("Generate");
        save.addActionListener(evt -> saveActionPerformed(evt));
        print = new javax.swing.JButton();
        print.setText("Print");
        print.addActionListener(evt -> printActionPerformed(evt));
        clear = new javax.swing.JButton();
        clear.setText("Reset dates");
        clear.addActionListener(evt -> clearActionPerformed(evt));
        back = new javax.swing.JButton();
        back.setText("Back");
        back.addActionListener(evt -> backActionPerformed(evt));
        scroll = new javax.swing.JScrollPane();
        area = new javax.swing.JTextArea(); scroll.setViewportView(area);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); setTitle("Tailoring Management - Report");
        GroupLayout layout = new GroupLayout(getContentPane()); getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(labelFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(from, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(labelTo, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(to, javax.swing.GroupLayout.PREFERRED_SIZE, 510, Short.MAX_VALUE)).addGroup(layout.createSequentialGroup().addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(print, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(clear, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(back, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 692, Short.MAX_VALUE))).addGap(20)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(from, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(labelTo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(to, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(save, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(print, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(clear, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(back, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 220, Short.MAX_VALUE)).addGap(20)));
        pack();
    }// </editor-fold>//GEN-END:initComponents
    private void saveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveActionPerformed
        try{area.setText(new BusinessDAO().report(LocalDate.parse(from.getText().trim()),LocalDate.parse(to.getText().trim())));}catch(java.time.format.DateTimeParseException e){JOptionPane.showMessageDialog(this,"Enter dates as YYYY-MM-DD.");}catch(Exception e){ModuleData.error(this,e);}
    }//GEN-LAST:event_saveActionPerformed
    private void printActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_printActionPerformed
        try{if(!area.getText().isBlank())area.print();}catch(Exception e){ModuleData.error(this,e);}
    }//GEN-LAST:event_printActionPerformed
    private void clearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearActionPerformed
        reset();area.setText("");
    }//GEN-LAST:event_clearActionPerformed
    private void backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backActionPerformed
        new Dashboard().setVisible(true); dispose();
    }//GEN-LAST:event_backActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel title;
    private javax.swing.JLabel labelFrom;
    private javax.swing.JTextField from;
    private javax.swing.JLabel labelTo;
    private javax.swing.JTextField to;
    private javax.swing.JButton save;
    private javax.swing.JButton print;
    private javax.swing.JButton clear;
    private javax.swing.JButton back;
    private javax.swing.JScrollPane scroll;
    private javax.swing.JTextArea area;
    // End of variables declaration//GEN-END:variables
}
