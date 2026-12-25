package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class AdminDashboard extends JFrame {
    public AdminDashboard(User user) {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(900,455));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        if(!user.role().equals("Admin")) throw new IllegalArgumentException();
        this.user=user;
        attempt(this,this::reload);
    }

    private final User user;

    private void reload() throws Exception {
        var m=query("SELECT (SELECT COUNT(*) FROM users WHERE role='User'), COUNT(*),"+
            "COUNT(IF(status='Pending',1,NULL)),COUNT(IF(status='Approved',1,NULL)),"+
            "COUNT(IF(status='Completed',1,NULL)),(SELECT COUNT(*) FROM sponsors) FROM requests");
        JLabel[] labels={val0,val1,val2,val3,val4,val5};
        for(int i=0;i<labels.length;i++) labels[i].setText(m.getValueAt(0,i).toString());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lbl0 = new javax.swing.JLabel();
        val0 = new javax.swing.JLabel();
        lbl1 = new javax.swing.JLabel();
        val1 = new javax.swing.JLabel();
        lbl2 = new javax.swing.JLabel();
        val2 = new javax.swing.JLabel();
        lbl3 = new javax.swing.JLabel();
        val3 = new javax.swing.JLabel();
        lbl4 = new javax.swing.JLabel();
        val4 = new javax.swing.JLabel();
        lbl5 = new javax.swing.JLabel();
        val5 = new javax.swing.JLabel();
        btnManageRequests = new javax.swing.JButton();
        btnManageSponsors = new javax.swing.JButton();
        btnViewUsers = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(916,494));
        getContentPane().setLayout(null);
        lblHeader.setText("   Admin Dashboard");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 900, 60);

        lbl0.setText("Total Users");
        lbl0.setBackground(new java.awt.Color(237, 240, 244));
        lbl0.setOpaque(true);
        lbl0.setHorizontalAlignment(0);
        lbl0.setFont(new java.awt.Font("Dialog", 1, 20));
        getContentPane().add(lbl0);
        lbl0.setBounds(24, 86, 276, 50);

        val0.setText("0");
        val0.setBackground(new java.awt.Color(237, 240, 244));
        val0.setForeground(new java.awt.Color(17, 17, 17));
        val0.setOpaque(true);
        val0.setHorizontalAlignment(0);
        val0.setFont(new java.awt.Font("Dialog", 1, 40));
        getContentPane().add(val0);
        val0.setBounds(24, 136, 276, 78);

        lbl1.setText("Total Requests");
        lbl1.setBackground(new java.awt.Color(237, 240, 244));
        lbl1.setOpaque(true);
        lbl1.setHorizontalAlignment(0);
        lbl1.setFont(new java.awt.Font("Dialog", 1, 20));
        getContentPane().add(lbl1);
        lbl1.setBounds(312, 86, 276, 50);

        val1.setText("0");
        val1.setBackground(new java.awt.Color(237, 240, 244));
        val1.setForeground(new java.awt.Color(17, 17, 17));
        val1.setOpaque(true);
        val1.setHorizontalAlignment(0);
        val1.setFont(new java.awt.Font("Dialog", 1, 40));
        getContentPane().add(val1);
        val1.setBounds(312, 136, 276, 78);

        lbl2.setText("Pending");
        lbl2.setBackground(new java.awt.Color(237, 240, 244));
        lbl2.setOpaque(true);
        lbl2.setHorizontalAlignment(0);
        lbl2.setFont(new java.awt.Font("Dialog", 1, 20));
        getContentPane().add(lbl2);
        lbl2.setBounds(600, 86, 276, 50);

        val2.setText("0");
        val2.setBackground(new java.awt.Color(237, 240, 244));
        val2.setForeground(new java.awt.Color(205, 105, 0));
        val2.setOpaque(true);
        val2.setHorizontalAlignment(0);
        val2.setFont(new java.awt.Font("Dialog", 1, 40));
        getContentPane().add(val2);
        val2.setBounds(600, 136, 276, 78);

        lbl3.setText("Approved");
        lbl3.setBackground(new java.awt.Color(237, 240, 244));
        lbl3.setOpaque(true);
        lbl3.setHorizontalAlignment(0);
        lbl3.setFont(new java.awt.Font("Dialog", 1, 20));
        getContentPane().add(lbl3);
        lbl3.setBounds(24, 229, 276, 50);

        val3.setText("0");
        val3.setBackground(new java.awt.Color(237, 240, 244));
        val3.setForeground(new java.awt.Color(0, 133, 66));
        val3.setOpaque(true);
        val3.setHorizontalAlignment(0);
        val3.setFont(new java.awt.Font("Dialog", 1, 40));
        getContentPane().add(val3);
        val3.setBounds(24, 279, 276, 78);

        lbl4.setText("Completed");
        lbl4.setBackground(new java.awt.Color(237, 240, 244));
        lbl4.setOpaque(true);
        lbl4.setHorizontalAlignment(0);
        lbl4.setFont(new java.awt.Font("Dialog", 1, 20));
        getContentPane().add(lbl4);
        lbl4.setBounds(312, 229, 276, 50);

        val4.setText("0");
        val4.setBackground(new java.awt.Color(237, 240, 244));
        val4.setForeground(new java.awt.Color(0, 82, 188));
        val4.setOpaque(true);
        val4.setHorizontalAlignment(0);
        val4.setFont(new java.awt.Font("Dialog", 1, 40));
        getContentPane().add(val4);
        val4.setBounds(312, 279, 276, 78);

        lbl5.setText("Sponsors");
        lbl5.setBackground(new java.awt.Color(237, 240, 244));
        lbl5.setOpaque(true);
        lbl5.setHorizontalAlignment(0);
        lbl5.setFont(new java.awt.Font("Dialog", 1, 20));
        getContentPane().add(lbl5);
        lbl5.setBounds(600, 229, 276, 50);

        val5.setText("0");
        val5.setBackground(new java.awt.Color(237, 240, 244));
        val5.setForeground(new java.awt.Color(17, 17, 17));
        val5.setOpaque(true);
        val5.setHorizontalAlignment(0);
        val5.setFont(new java.awt.Font("Dialog", 1, 40));
        getContentPane().add(val5);
        val5.setBounds(600, 279, 276, 78);

        btnManageRequests.setText("Manage Requests");
        btnManageRequests.setBackground(new java.awt.Color(0, 128, 128));
        btnManageRequests.setForeground(new java.awt.Color(255, 255, 255));
        btnManageRequests.setOpaque(true);
        btnManageRequests.setFocusPainted(false);
        btnManageRequests.setFont(new java.awt.Font("Dialog", 1, 14));
        btnManageRequests.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageRequestsActionPerformed(evt);
            }
        });
        getContentPane().add(btnManageRequests);
        btnManageRequests.setBounds(24, 383, 210, 44);

        btnManageSponsors.setText("Manage Sponsors");
        btnManageSponsors.setBackground(new java.awt.Color(0, 128, 128));
        btnManageSponsors.setForeground(new java.awt.Color(255, 255, 255));
        btnManageSponsors.setOpaque(true);
        btnManageSponsors.setFocusPainted(false);
        btnManageSponsors.setFont(new java.awt.Font("Dialog", 1, 14));
        btnManageSponsors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageSponsorsActionPerformed(evt);
            }
        });
        getContentPane().add(btnManageSponsors);
        btnManageSponsors.setBounds(243, 383, 210, 44);

        btnViewUsers.setText("View Users");
        btnViewUsers.setBackground(new java.awt.Color(0, 128, 128));
        btnViewUsers.setForeground(new java.awt.Color(255, 255, 255));
        btnViewUsers.setOpaque(true);
        btnViewUsers.setFocusPainted(false);
        btnViewUsers.setFont(new java.awt.Font("Dialog", 1, 14));
        btnViewUsers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewUsersActionPerformed(evt);
            }
        });
        getContentPane().add(btnViewUsers);
        btnViewUsers.setBounds(462, 383, 148, 44);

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
        btnRefresh.setBounds(619, 383, 124, 44);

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
        btnLogout.setBounds(752, 383, 124, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnManageRequestsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageRequestsActionPerformed
        attempt(this, () -> {
            open(this,new ManageRequestsFrame(user));
        });
    }//GEN-LAST:event_btnManageRequestsActionPerformed

    private void btnManageSponsorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageSponsorsActionPerformed
        attempt(this, () -> {
            open(this,new ManageSponsorsFrame(user));
        });
    }//GEN-LAST:event_btnManageSponsorsActionPerformed

    private void btnViewUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewUsersActionPerformed
        attempt(this, () -> {
            JTable table=new JTable();
            showRows(table,query("SELECT user_id ID,full_name Name,username Username,district District,phone Phone,role Role FROM users"));
            JScrollPane pane=new JScrollPane(table);
            pane.setPreferredSize(new java.awt.Dimension(710,280));
            JOptionPane.showMessageDialog(this,pane,"Registered accounts",JOptionPane.PLAIN_MESSAGE);
        });
    }//GEN-LAST:event_btnViewUsersActionPerformed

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
    private javax.swing.JLabel lbl0;
    private javax.swing.JLabel val0;
    private javax.swing.JLabel lbl1;
    private javax.swing.JLabel val1;
    private javax.swing.JLabel lbl2;
    private javax.swing.JLabel val2;
    private javax.swing.JLabel lbl3;
    private javax.swing.JLabel val3;
    private javax.swing.JLabel lbl4;
    private javax.swing.JLabel val4;
    private javax.swing.JLabel lbl5;
    private javax.swing.JLabel val5;
    private javax.swing.JButton btnManageRequests;
    private javax.swing.JButton btnManageSponsors;
    private javax.swing.JButton btnViewUsers;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnLogout;
    // End of variables declaration//GEN-END:variables
}
