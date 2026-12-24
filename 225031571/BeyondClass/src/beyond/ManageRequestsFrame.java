package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class ManageRequestsFrame extends JFrame {
    public ManageRequestsFrame(User user) {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(875,575));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        if(!user.role().equals("Admin")) throw new IllegalArgumentException();
        this.user=user;
        cmbStatus.setModel(new DefaultComboBoxModel(Request.STATES));
        tblRequests.getSelectionModel().addListSelectionListener(e->{ if(!e.getValueIsAdjusting()) fill(); });
        txtSearch.addActionListener(e->btnSearch.doClick());
        attempt(this,this::reload);
    }

    private final User user;

    private void reload() throws Exception {
        tblRequests.clearSelection();
        cmbSponsor.removeAllItems();
        cmbSponsor.addItem(new Sponsor(null,"Unassigned"));
        var sponsors=Sponsor.list("");
        for(int i=0;i<sponsors.getRowCount();i++)
            cmbSponsor.addItem(new Sponsor((Integer)sponsors.getValueAt(i,0),sponsors.getValueAt(i,1)+" – "+sponsors.getValueAt(i,2)));
        String term="%"+txtSearch.getText().strip()+"%";
        var rows=query("SELECT r.request_id ID,u.full_name Applicant,r.assistance Assistance,r.status Status,"+
            "r.sponsor_id,r.admin_comment,r.description,r.district,r.amount,r.request_date,r.category,u.phone "+
            "FROM requests r JOIN users u ON u.user_id=r.user_id WHERE u.full_name LIKE ? OR r.assistance LIKE ? OR r.status LIKE ? OR r.request_id LIKE ? ORDER BY r.request_id DESC",
            term,term,term,term);
        showRows(tblRequests,rows);
        while(tblRequests.getColumnCount()>4) tblRequests.removeColumn(tblRequests.getColumnModel().getColumn(4));
        fill();
    }
    private void fill() {
        int row=tblRequests.getSelectedRow();
        if(cmbSponsor.getItemCount()==0) return;
        cmbSponsor.setSelectedIndex(0);
        areComment.setText("");
        cmbStatus.setSelectedIndex(0);
        if(row<0) return;
        var m=tblRequests.getModel();
        cmbStatus.setSelectedItem(m.getValueAt(row,3));
        areComment.setText((String)m.getValueAt(row,5));
        for(int i=1;i<cmbSponsor.getItemCount();i++)
            if(((Sponsor)cmbSponsor.getItemAt(i)).id().equals(m.getValueAt(row,4))) cmbSponsor.setSelectedIndex(i);
    }
    private void details() throws Exception {
        int id=selected(tblRequests);
        int row=tblRequests.getSelectedRow();
        var m=tblRequests.getModel();
        JTextArea text=new JTextArea(14,42);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        for(int i:new int[]{1,11,10,2,7,8,9,3,6}) text.append(m.getColumnName(i)+": "+m.getValueAt(row,i)+"\n");
        text.setCaretPosition(0);
        JOptionPane.showMessageDialog(this,new JScrollPane(text),"Request #"+id,JOptionPane.PLAIN_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        tblRequests = new javax.swing.JTable();
        scrolltblRequests = new javax.swing.JScrollPane();
        lblSponsor = new javax.swing.JLabel();
        cmbSponsor = new javax.swing.JComboBox();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox();
        lblComment = new javax.swing.JLabel();
        areComment = new javax.swing.JTextArea();
        scrollareComment = new javax.swing.JScrollPane();
        btnUpdateStatus = new javax.swing.JButton();
        btnAssignSponsor = new javax.swing.JButton();
        btnViewDetails = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(891,614));
        getContentPane().setLayout(null);
        lblHeader.setText("   Manage Requests");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 875, 60);

        lblSearch.setText("Search:");
        lblSearch.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblSearch);
        lblSearch.setBounds(25, 80, 90, 36);

        txtSearch.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtSearch);
        txtSearch.setBounds(115, 80, 590, 36);

        btnSearch.setText("Search");
        btnSearch.setBackground(new java.awt.Color(0, 128, 128));
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setOpaque(true);
        btnSearch.setFocusPainted(false);
        btnSearch.setFont(new java.awt.Font("Dialog", 1, 15));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        getContentPane().add(btnSearch);
        btnSearch.setBounds(718, 80, 130, 36);

        tblRequests.setFont(new java.awt.Font("Dialog", 0, 16));
        scrolltblRequests.setViewportView(tblRequests);
        getContentPane().add(scrolltblRequests);
        scrolltblRequests.setBounds(25, 130, 825, 176);

        lblSponsor.setText("Assign Sponsor:");
        lblSponsor.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblSponsor);
        lblSponsor.setBounds(30, 322, 181, 36);

        cmbSponsor.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(cmbSponsor);
        cmbSponsor.setBounds(215, 322, 630, 36);

        lblStatus.setText("Status:");
        lblStatus.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblStatus);
        lblStatus.setBounds(30, 368, 181, 36);

        cmbStatus.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(cmbStatus);
        cmbStatus.setBounds(215, 368, 630, 36);

        lblComment.setText("Admin Comment:");
        lblComment.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblComment);
        lblComment.setBounds(30, 414, 181, 36);

        areComment.setLineWrap(true);
        areComment.setWrapStyleWord(true);
        areComment.setFont(new java.awt.Font("Dialog", 0, 16));
        scrollareComment.setViewportView(areComment);
        getContentPane().add(scrollareComment);
        scrollareComment.setBounds(215, 414, 630, 72);

        btnUpdateStatus.setText("Update Status");
        btnUpdateStatus.setBackground(new java.awt.Color(0, 128, 128));
        btnUpdateStatus.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdateStatus.setOpaque(true);
        btnUpdateStatus.setFocusPainted(false);
        btnUpdateStatus.setFont(new java.awt.Font("Dialog", 1, 14));
        btnUpdateStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateStatusActionPerformed(evt);
            }
        });
        getContentPane().add(btnUpdateStatus);
        btnUpdateStatus.setBounds(24, 506, 180, 44);

        btnAssignSponsor.setText("Assign Sponsor");
        btnAssignSponsor.setBackground(new java.awt.Color(0, 128, 128));
        btnAssignSponsor.setForeground(new java.awt.Color(255, 255, 255));
        btnAssignSponsor.setOpaque(true);
        btnAssignSponsor.setFocusPainted(false);
        btnAssignSponsor.setFont(new java.awt.Font("Dialog", 1, 14));
        btnAssignSponsor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignSponsorActionPerformed(evt);
            }
        });
        getContentPane().add(btnAssignSponsor);
        btnAssignSponsor.setBounds(213, 506, 193, 44);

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
        btnViewDetails.setBounds(415, 506, 161, 44);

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
        btnRefresh.setBounds(585, 506, 129, 44);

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
        btnBack.setBounds(723, 506, 129, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        attempt(this, () -> {
            reload();
        });
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnUpdateStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateStatusActionPerformed
        attempt(this, () -> {
            DatabaseConnection.update("UPDATE requests SET status=?,admin_comment=? WHERE request_id=?",cmbStatus.getSelectedItem(),areComment.getText(),selected(tblRequests));
            reload();
        });
    }//GEN-LAST:event_btnUpdateStatusActionPerformed

    private void btnAssignSponsorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignSponsorActionPerformed
        attempt(this, () -> {
            Sponsor s=(Sponsor)cmbSponsor.getSelectedItem();
            DatabaseConnection.update("UPDATE requests SET sponsor_id=? WHERE request_id=?",s.id(),selected(tblRequests));
            reload();
        });
    }//GEN-LAST:event_btnAssignSponsorActionPerformed

    private void btnViewDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewDetailsActionPerformed
        attempt(this, () -> {
            details();
        });
    }//GEN-LAST:event_btnViewDetailsActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        attempt(this, () -> {
            txtSearch.setText(""); reload();
        });
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        attempt(this, () -> {
            open(this,new AdminDashboard(user));
        });
    }//GEN-LAST:event_btnBackActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JButton btnSearch;
    private javax.swing.JTable tblRequests;
    private javax.swing.JScrollPane scrolltblRequests;
    private javax.swing.JLabel lblSponsor;
    private javax.swing.JComboBox cmbSponsor;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JComboBox cmbStatus;
    private javax.swing.JLabel lblComment;
    private javax.swing.JTextArea areComment;
    private javax.swing.JScrollPane scrollareComment;
    private javax.swing.JButton btnUpdateStatus;
    private javax.swing.JButton btnAssignSponsor;
    private javax.swing.JButton btnViewDetails;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnBack;
    // End of variables declaration//GEN-END:variables
}
