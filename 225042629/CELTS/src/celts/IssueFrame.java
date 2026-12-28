package celts;

public class IssueFrame extends javax.swing.JFrame {
    public IssueFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lblborrower = new javax.swing.JLabel();
        borrower = new javax.swing.JComboBox();
        lblitem = new javax.swing.JLabel();
        item = new javax.swing.JComboBox();
        lblissued = new javax.swing.JLabel();
        issued = new javax.swing.JTextField();
        lbldue = new javax.swing.JLabel();
        due = new javax.swing.JTextField();
        hint = new javax.swing.JLabel();
        btnIssue = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Issue Equipment");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(806, 489));
        getContentPane().setLayout(null);
        heading.setText("   Issue Equipment");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 790, 56);
        lblborrower.setText("Borrower");
        lblborrower.setForeground(new java.awt.Color(0x102b48));
        lblborrower.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblborrower);
        lblborrower.setBounds(36, 87, 202, 32);
        borrower.setForeground(new java.awt.Color(0x102b48));
        borrower.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(borrower);
        borrower.setBounds(241, 87, 513, 34);
        lblitem.setText("Equipment");
        lblitem.setForeground(new java.awt.Color(0x102b48));
        lblitem.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblitem);
        lblitem.setBounds(36, 143, 202, 32);
        item.setForeground(new java.awt.Color(0x102b48));
        item.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(item);
        item.setBounds(241, 143, 513, 34);
        lblissued.setText("Issue date");
        lblissued.setForeground(new java.awt.Color(0x102b48));
        lblissued.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblissued);
        lblissued.setBounds(36, 199, 202, 32);
        issued.setForeground(new java.awt.Color(0x102b48));
        issued.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(issued);
        issued.setBounds(241, 199, 513, 34);
        lbldue.setText("Due date");
        lbldue.setForeground(new java.awt.Color(0x102b48));
        lbldue.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lbldue);
        lbldue.setBounds(36, 255, 202, 32);
        due.setForeground(new java.awt.Color(0x102b48));
        due.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(due);
        due.setBounds(241, 255, 513, 34);
        hint.setText("Dates use YYYY-MM-DD. Reserved items go to the approved student only.");
        hint.setForeground(new java.awt.Color(0x102b48));
        hint.setFont(new java.awt.Font("Dialog", 1, 14));
        getContentPane().add(hint);
        hint.setBounds(36, 300, 720, 31);
        btnIssue.setText("Issue Equipment");
        btnIssue.setBackground(new java.awt.Color(0x145db7));
        btnIssue.setForeground(new java.awt.Color(0xffffff));
        btnIssue.setFont(new java.awt.Font("Dialog", 1, 15));
        btnIssue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIssueActionPerformed(evt);
            }
        });
        getContentPane().add(btnIssue);
        btnIssue.setBounds(36, 338, 718, 40);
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
        btnBack.setBounds(24, 397, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 396, 485, 36);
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
        btnRefresh.setBounds(651, 397, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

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
    javax.swing.JLabel lblborrower;
    javax.swing.JComboBox borrower;
    javax.swing.JLabel lblitem;
    javax.swing.JComboBox item;
    javax.swing.JLabel lblissued;
    javax.swing.JTextField issued;
    javax.swing.JLabel lbldue;
    javax.swing.JTextField due;
    javax.swing.JLabel hint;
    javax.swing.JButton btnIssue;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
