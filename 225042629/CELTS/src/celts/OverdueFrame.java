package celts;

public class OverdueFrame extends javax.swing.JFrame {
    public OverdueFrame() {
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
        btnReturns = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Overdue Loans");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(976, 579));
        getContentPane().setLayout(null);
        heading.setText("   Overdue Loans");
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
        btnReturns.setText("Open returns");
        btnReturns.setBackground(new java.awt.Color(0x145db7));
        btnReturns.setForeground(new java.awt.Color(0xffffff));
        btnReturns.setFont(new java.awt.Font("Dialog", 1, 15));
        btnReturns.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReturnsActionPerformed(evt);
            }
        });
        getContentPane().add(btnReturns);
        btnReturns.setBounds(24, 427, 912, 40);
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

    private void btnReturnsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReturnsActionPerformed
        Controller.click(this, "Returns");
    }//GEN-LAST:event_btnReturnsActionPerformed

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
    javax.swing.JButton btnReturns;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
