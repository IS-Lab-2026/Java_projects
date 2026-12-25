package com.mycompany.tailoringmanagement;

public class Dashboard extends javax.swing.JFrame {
    public Dashboard() { initComponents(); Theme.apply(this); setLocationRelativeTo(null); try {lblWelcome.setText(AuthDAO.name+" | "+new BusinessDAO().summary());pack();}catch(Exception e){lblWelcome.setText(e.getMessage());} javax.swing.JMenuBar bar=new javax.swing.JMenuBar();javax.swing.JMenu menu=new javax.swing.JMenu("Tools");bar.add(menu);for(String kind:new String[]{"orders","payments","production"}){javax.swing.JMenuItem item=new javax.swing.JMenuItem(kind+" history");menu.add(item);item.addActionListener(e->{try{var area=new javax.swing.JTextArea(new BusinessDAO().history(kind),20,65);area.setEditable(false);javax.swing.JOptionPane.showMessageDialog(this,new javax.swing.JScrollPane(area));}catch(Exception ex){javax.swing.JOptionPane.showMessageDialog(this,ex.getMessage());}});}if("ADMIN".equals(AuthDAO.role)){javax.swing.JMenuItem item=new javax.swing.JMenuItem("Create account");menu.add(item);item.addActionListener(e->{var full=new javax.swing.JTextField();var user=new javax.swing.JTextField();var pw=new javax.swing.JPasswordField();var role=new javax.swing.JComboBox<>(new String[]{"STAFF","ADMIN"});if(javax.swing.JOptionPane.showConfirmDialog(this,new Object[]{"Full name",full,"Username",user,"Password (10+ characters)",pw,"Role",role},"New account",2)==0){char[] secret=pw.getPassword();try{AuthDAO.create(full.getText().trim(),user.getText().trim(),secret,(String)role.getSelectedItem());javax.swing.JOptionPane.showMessageDialog(this,"Account created");}catch(Exception ex){javax.swing.JOptionPane.showMessageDialog(this,ex.getMessage());}finally{java.util.Arrays.fill(secret,'\0');}}});}FinalTools.add(this,menu);setJMenuBar(bar);pack(); }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("TAILORING MANAGEMENT SYSTEM");
        lblWelcome = new javax.swing.JLabel();
        lblWelcome.setText("Welcome, Admin");
        btnCustomer = new javax.swing.JButton();
        btnCustomer.setText("Customers");
        btnCustomer.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnCustomerActionPerformed(evt); } });
        btnMeasurement = new javax.swing.JButton();
        btnMeasurement.setText("Measurement");
        btnMeasurement.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnMeasurementActionPerformed(evt); } });
        btnOrder = new javax.swing.JButton();
        btnOrder.setText("Order");
        btnOrder.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnOrderActionPerformed(evt); } });
        btnPayment = new javax.swing.JButton();
        btnPayment.setText("Payment");
        btnPayment.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnPaymentActionPerformed(evt); } });
        btnProduction = new javax.swing.JButton();
        btnProduction.setText("Production");
        btnProduction.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnProductionActionPerformed(evt); } });
        btnReport = new javax.swing.JButton();
        btnReport.setText("Report");
        btnReport.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnReportActionPerformed(evt); } });
        btnLogout = new javax.swing.JButton();
        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() { public void actionPerformed(java.awt.event.ActionEvent evt) { btnLogoutActionPerformed(evt); } });
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tailoring Management - Dashboard");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnMeasurement, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnPayment, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnProduction, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(12).addComponent(btnReport, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))).addGap(20)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(20).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnMeasurement, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnPayment, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnProduction, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnReport, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(20)));
        pack();
    }// </editor-fold>//GEN-END:initComponents
    private void btnCustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCustomerActionPerformed
        new Customer().setVisible(true); dispose();
    }//GEN-LAST:event_btnCustomerActionPerformed
    private void btnMeasurementActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMeasurementActionPerformed
        new Measurement().setVisible(true); dispose();
    }//GEN-LAST:event_btnMeasurementActionPerformed
    private void btnOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrderActionPerformed
        new Order().setVisible(true); dispose();
    }//GEN-LAST:event_btnOrderActionPerformed
    private void btnPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentActionPerformed
        new Payment().setVisible(true); dispose();
    }//GEN-LAST:event_btnPaymentActionPerformed
    private void btnProductionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProductionActionPerformed
        new Production().setVisible(true); dispose();
    }//GEN-LAST:event_btnProductionActionPerformed
    private void btnReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportActionPerformed
        new Report().setVisible(true); dispose();
    }//GEN-LAST:event_btnReportActionPerformed
    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        AuthDAO.role=""; AuthDAO.name=""; new Login().setVisible(true); dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JButton btnCustomer;
    private javax.swing.JButton btnMeasurement;
    private javax.swing.JButton btnOrder;
    private javax.swing.JButton btnPayment;
    private javax.swing.JButton btnProduction;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton btnLogout;
    // End of variables declaration//GEN-END:variables
}
