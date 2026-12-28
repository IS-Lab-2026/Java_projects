package celts;

public class ReturnFrame extends javax.swing.JFrame {
    public ReturnFrame() {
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
        lblreturned = new javax.swing.JLabel();
        returned = new javax.swing.JTextField();
        maintenance = new javax.swing.JCheckBox();
        btnReceive = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        status = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CELTS - Return Equipment");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(1006, 594));
        getContentPane().setLayout(null);
        heading.setText("   Return Equipment");
        heading.setBackground(new java.awt.Color(0x102e59));
        heading.setOpaque(true);
        heading.setForeground(new java.awt.Color(0xffffff));
        heading.setFont(new java.awt.Font("Dialog", 1, 22));
        getContentPane().add(heading);
        heading.setBounds(0, 0, 990, 56);
        lblsearch.setText("Search");
        lblsearch.setForeground(new java.awt.Color(0x102b48));
        lblsearch.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblsearch);
        lblsearch.setBounds(24, 76, 77, 32);
        search.setForeground(new java.awt.Color(0x102b48));
        search.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(search);
        search.setBounds(104, 76, 700, 34);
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
        btnSearch.setBounds(820, 76, 146, 34);
        table.setForeground(new java.awt.Color(0x102b48));
        table.setFont(new java.awt.Font("Dialog", 0, 15));
        scroll.setViewportView(table);
        getContentPane().add(scroll);
        scroll.setBounds(24, 130, 942, 230);
        lblreturned.setText("Return date");
        lblreturned.setForeground(new java.awt.Color(0x102b48));
        lblreturned.setFont(new java.awt.Font("Dialog", 1, 15));
        getContentPane().add(lblreturned);
        lblreturned.setBounds(24, 380, 147, 32);
        returned.setForeground(new java.awt.Color(0x102b48));
        returned.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(returned);
        returned.setBounds(174, 380, 255, 34);
        maintenance.setText("Needs maintenance");
        maintenance.setBackground(new java.awt.Color(0xdeeeff));
        maintenance.setForeground(new java.awt.Color(0x102b48));
        maintenance.setFont(new java.awt.Font("Dialog", 0, 15));
        getContentPane().add(maintenance);
        maintenance.setBounds(480, 380, 460, 34);
        btnReceive.setText("Record Return");
        btnReceive.setBackground(new java.awt.Color(0x145db7));
        btnReceive.setForeground(new java.awt.Color(0xffffff));
        btnReceive.setFont(new java.awt.Font("Dialog", 1, 15));
        btnReceive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReceiveActionPerformed(evt);
            }
        });
        getContentPane().add(btnReceive);
        btnReceive.setBounds(24, 440, 942, 40);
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
        btnBack.setBounds(24, 502, 110, 34);
        status.setText("Checking database...");
        status.setForeground(new java.awt.Color(0x102b48));
        status.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(status);
        status.setBounds(150, 501, 685, 36);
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
        btnRefresh.setBounds(851, 502, 115, 34);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        Controller.click(this, "Search");
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnReceiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReceiveActionPerformed
        Controller.click(this, "Receive");
    }//GEN-LAST:event_btnReceiveActionPerformed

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
    javax.swing.JLabel lblreturned;
    javax.swing.JTextField returned;
    javax.swing.JCheckBox maintenance;
    javax.swing.JButton btnReceive;
    javax.swing.JButton btnBack;
    javax.swing.JLabel status;
    javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
