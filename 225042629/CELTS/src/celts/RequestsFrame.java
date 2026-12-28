package celts;

public class RequestsFrame extends javax.swing.JFrame {
    public RequestsFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");
        search.setName("search");
        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lblsearch = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        table = new javax.swing.JTable();
        scroll = new javax.swing.JScrollPane();
        btnApprove = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        btnIssue = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Loan Requests");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(976, 579));
        getContentPane().setLayout(null);
        heading.setText("   Loan Requests");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 960, 56);
        lblsearch.setText("Search");
        lblsearch.setForeground(new java.awt.Color(0x102b48));
        lblsearch.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblsearch);
        lblsearch.setBounds(24, 77, 77, 32);
        search.setForeground(new java.awt.Color(0x102b48));
        search.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(search);
        search.setBounds(104, 77, 670, 34);
        btnSearch.setText("Search");
        btnSearch.setBackground(new java.awt.Color(0x145db7));
        btnSearch.setForeground(new java.awt.Color(0xffffff));
        btnSearch.setFont(new java.awt.Font("Dialog", 1, 15));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        getContentPane().add(btnSearch);
        btnSearch.setBounds(790, 77, 146, 34);
        table.setForeground(new java.awt.Color(0x102b48));
        table.setFont(new java.awt.Font("Dialog", 0, 15));
        scroll.setViewportView(table);
        getContentPane().add(scroll);
        scroll.setBounds(24, 130, 912, 288);
        btnApprove.setText("Approve");
        btnApprove.setBackground(new java.awt.Color(0x145db7));
        btnApprove.setForeground(new java.awt.Color(0xffffff));
        btnApprove.setFont(new java.awt.Font("Dialog", 1, 15));
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });
        getContentPane().add(btnApprove);
        btnApprove.setBounds(24, 427, 297, 40);
        btnReject.setText("Reject / Release");
        btnReject.setBackground(new java.awt.Color(0x145db7));
        btnReject.setForeground(new java.awt.Color(0xffffff));
        btnReject.setFont(new java.awt.Font("Dialog", 1, 15));
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        getContentPane().add(btnReject);
        btnReject.setBounds(331, 427, 297, 40);
        btnIssue.setText("Issue approved item");
        btnIssue.setBackground(new java.awt.Color(0x145db7));
        btnIssue.setForeground(new java.awt.Color(0xffffff));
        btnIssue.setFont(new java.awt.Font("Dialog", 1, 15));
        btnIssue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIssueActionPerformed(evt);
            }
        });
        getContentPane().add(btnIssue);
        btnIssue.setBounds(638, 427, 297, 40);
        btnBack.setText("Back");
        btnBack.setBackground(new java.awt.Color(0x102e59));
        btnBack.setForeground(new java.awt.Color(0xffffff));
        btnBack.setFont(new java.awt.Font("Dialog", 1, 15));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        getContentPane().add(btnBack);
        btnBack.setBounds(24, 487, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 486, 655, 36);
        btnRefresh.setText("Refresh");
        btnRefresh.setBackground(new java.awt.Color(0x145db7));
        btnRefresh.setForeground(new java.awt.Color(0xffffff));
        btnRefresh.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        getContentPane().add(btnRefresh);
        btnRefresh.setBounds(821, 487, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        Controller.click(this, "Search");
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        Controller.click(this, "Approve");
    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        Controller.click(this, "Reject");
    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnIssueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIssueActionPerformed
        Controller.click(this, "Issue");
    }//GEN-LAST:event_btnIssueActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        Controller.click(this, "Back");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel lblsearch;
    javax.swing.JTextField search;
    javax.swing.JButton btnSearch;
    javax.swing.JTable table;
    javax.swing.JScrollPane scroll;
    javax.swing.JButton btnApprove;
    javax.swing.JButton btnReject;
    javax.swing.JButton btnIssue;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
