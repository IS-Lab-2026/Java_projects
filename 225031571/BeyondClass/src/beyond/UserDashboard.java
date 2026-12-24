package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class UserDashboard extends JFrame {
    public UserDashboard(User user) {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(880,465));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        if(!user.role().equals("User")) throw new IllegalArgumentException();
        this.user=user;
        lblWelcome.setText("Welcome, "+user.name());
        attempt(this,this::reload);
    }

    private final User user;

    private void reload() throws Exception {
        showRows(tblRequests,Request.mine(user));
    }
    private int pending() throws Exception {
        int id=selected(tblRequests);
        if(!"Pending".equals(tblRequests.getValueAt(tblRequests.getSelectedRow(),3)))
            throw new Exception("Only pending requests can be edited or deleted.");
        return id;
    }
    private void details() throws Exception {
        int id=selected(tblRequests);
        var m=Request.details(user,id);
        JTextArea text=new JTextArea(13,40);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        String[] labels={"Category","Assistance","District","Amount (RWF)","Description","Status","Admin comment","Date"};
        for(int i=0;i<labels.length;i++) text.append(labels[i]+": "+m.getValueAt(0,i)+"\n");
        text.setCaretPosition(0);
        JOptionPane.showMessageDialog(this,new JScrollPane(text),"Request #"+id,JOptionPane.PLAIN_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        lblRequests = new javax.swing.JLabel();
        tblRequests = new javax.swing.JTable();
        scrolltblRequests = new javax.swing.JScrollPane();
        btnNewRequest = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnViewDetails = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(896,504));
        getContentPane().setLayout(null);
        lblHeader.setText("   User Dashboard");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 880, 60);

        lblWelcome.setText("Welcome");
        lblWelcome.setFont(new java.awt.Font("Dialog", 1, 24));
        getContentPane().add(lblWelcome);
        lblWelcome.setBounds(25, 78, 825, 42);

        lblRequests.setText("My Requests");
        lblRequests.setFont(new java.awt.Font("Dialog", 1, 19));
        getContentPane().add(lblRequests);
        lblRequests.setBounds(25, 127, 400, 33);

        tblRequests.setFont(new java.awt.Font("Dialog", 0, 16));
        scrolltblRequests.setViewportView(tblRequests);
        getContentPane().add(scrolltblRequests);
        scrolltblRequests.setBounds(25, 170, 830, 192);

        btnNewRequest.setText("New Request");
        btnNewRequest.setBackground(new java.awt.Color(0, 128, 128));
        btnNewRequest.setForeground(new java.awt.Color(255, 255, 255));
        btnNewRequest.setOpaque(true);
        btnNewRequest.setFocusPainted(false);
        btnNewRequest.setFont(new java.awt.Font("Dialog", 1, 14));
        btnNewRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewRequestActionPerformed(evt);
            }
        });
        getContentPane().add(btnNewRequest);
        btnNewRequest.setBounds(24, 391, 176, 44);

        btnEdit.setText("Edit");
        btnEdit.setBackground(new java.awt.Color(96, 104, 112));
        btnEdit.setForeground(new java.awt.Color(255, 255, 255));
        btnEdit.setOpaque(true);
        btnEdit.setFocusPainted(false);
        btnEdit.setFont(new java.awt.Font("Dialog", 1, 14));
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        getContentPane().add(btnEdit);
        btnEdit.setBounds(209, 391, 94, 44);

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
        btnDelete.setBounds(312, 391, 117, 44);

        btnViewDetails.setText("View Details");
        btnViewDetails.setBackground(new java.awt.Color(96, 104, 112));
        btnViewDetails.setForeground(new java.awt.Color(255, 255, 255));
        btnViewDetails.setOpaque(true);
        btnViewDetails.setFocusPainted(false);
        btnViewDetails.setFont(new java.awt.Font("Dialog", 1, 14));
        btnViewDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewDetailsActionPerformed(evt);
            }
        });
        getContentPane().add(btnViewDetails);
        btnViewDetails.setBounds(438, 391, 164, 44);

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
        btnRefresh.setBounds(611, 391, 117, 44);

        btnLogout.setText("Logout");
        btnLogout.setBackground(new java.awt.Color(207, 39, 59));
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setOpaque(true);
        btnLogout.setFocusPainted(false);
        btnLogout.setFont(new java.awt.Font("Dialog", 1, 14));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogout);
        btnLogout.setBounds(737, 391, 117, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNewRequestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewRequestActionPerformed
        attempt(this, () -> {
            open(this,new RequestFrame(user,0));
        });
    }//GEN-LAST:event_btnNewRequestActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        attempt(this, () -> {
            open(this,new RequestFrame(user,pending()));
        });
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        attempt(this, () -> {
            int id=pending();
            if(confirm(this,"Delete request #"+id+"?")) { Request.delete(user,id); reload(); }
        });
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnViewDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewDetailsActionPerformed
        attempt(this, () -> {
            details();
        });
    }//GEN-LAST:event_btnViewDetailsActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        attempt(this, () -> {
            reload();
        });
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        attempt(this, () -> {
            open(this,new WelcomeFrame());
        });
    }//GEN-LAST:event_btnLogoutActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblRequests;
    private javax.swing.JTable tblRequests;
    private javax.swing.JScrollPane scrolltblRequests;
    private javax.swing.JButton btnNewRequest;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnViewDetails;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnLogout;
    // End of variables declaration//GEN-END:variables
}
