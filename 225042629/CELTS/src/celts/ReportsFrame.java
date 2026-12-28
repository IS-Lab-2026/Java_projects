package celts;

public class ReportsFrame extends javax.swing.JFrame {
    public ReportsFrame() {
        initComponents();
        getContentPane().setBackground(new java.awt.Color(0xdeeeff));
        status.setName("databaseStatus");

        Controller.setup(this);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        heading = new javax.swing.JLabel();
        lblfromDate = new javax.swing.JLabel();
        fromDate = new javax.swing.JTextField();
        lbltoDate = new javax.swing.JLabel();
        toDate = new javax.swing.JTextField();
        btnRun = new javax.swing.JButton();
        stats = new javax.swing.JLabel();
        summary = new javax.swing.JLabel();
        table = new javax.swing.JTable();
        scroll = new javax.swing.JScrollPane();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Reports  /  Lending History");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(1026, 629));
        getContentPane().setLayout(null);
        heading.setText("   Reports  /  Lending History");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 1010, 56);
        lblfromDate.setText("Issued from");
        lblfromDate.setForeground(new java.awt.Color(0x102b48));
        lblfromDate.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblfromDate);
        lblfromDate.setBounds(24, 74, 108, 32);
        fromDate.setForeground(new java.awt.Color(0x102b48));
        fromDate.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(fromDate);
        fromDate.setBounds(135, 74, 195, 34);
        lbltoDate.setText("Through");
        lbltoDate.setForeground(new java.awt.Color(0x102b48));
        lbltoDate.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lbltoDate);
        lbltoDate.setBounds(350, 74, 92, 32);
        toDate.setForeground(new java.awt.Color(0x102b48));
        toDate.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(toDate);
        toDate.setBounds(445, 74, 185, 34);
        btnRun.setText("Generate Report");
        btnRun.setBackground(new java.awt.Color(0x145db7));
        btnRun.setForeground(new java.awt.Color(0xffffff));
        btnRun.setFont(new java.awt.Font("Dialog", 1, 15));
        btnRun.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRunActionPerformed(evt);
            }
        });
        getContentPane().add(btnRun);
        btnRun.setBounds(655, 74, 328, 35);
        stats.setText("Inventory today");
        stats.setForeground(new java.awt.Color(0x102b48));
        stats.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(stats);
        stats.setBounds(24, 126, 960, 38);
        summary.setText("Loans issued during the selected dates");
        summary.setForeground(new java.awt.Color(0x102b48));
        summary.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(summary);
        summary.setBounds(24, 171, 960, 38);
        table.setForeground(new java.awt.Color(0x102b48));
        table.setFont(new java.awt.Font("Dialog", 0, 15));
        scroll.setViewportView(table);
        getContentPane().add(scroll);
        scroll.setBounds(24, 218, 962, 297);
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
        btnBack.setBounds(24, 537, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 536, 705, 36);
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
        btnRefresh.setBounds(871, 537, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRunActionPerformed
        Controller.click(this, "Run");
    }//GEN-LAST:event_btnRunActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        Controller.click(this, "Back");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        Controller.click(this, "Refresh");
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel heading;
    javax.swing.JLabel lblfromDate;
    javax.swing.JTextField fromDate;
    javax.swing.JLabel lbltoDate;
    javax.swing.JTextField toDate;
    javax.swing.JButton btnRun;
    javax.swing.JLabel stats;
    javax.swing.JLabel summary;
    javax.swing.JTable table;
    javax.swing.JScrollPane scroll;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
