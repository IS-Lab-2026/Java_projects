package campusfix;

public final class CloseTicketPanel extends javax.swing.JPanel {
    public CloseTicketPanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        ticketLabel = new javax.swing.JLabel();
        costLabel = new javax.swing.JLabel();
        costField = new javax.swing.JTextField();
        costHelpLabel = new javax.swing.JLabel();
        backButton = new javax.swing.JButton();
        submitButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xFFFFFF));
        ticketLabel.setText("Selected ticket");
        ticketLabel.setFont(new java.awt.Font("Dialog", 1, 17));
        ticketLabel.setForeground(new java.awt.Color(0x0C2347));
        costLabel.setText("Replacement cost");
        costLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        costLabel.setForeground(new java.awt.Color(0x0C2347));
        costField.setText("0");
        costField.setColumns(28);
        costHelpLabel.setText("Enter 0 if no parts were replaced.");
        costHelpLabel.setFont(new java.awt.Font("Dialog", 0, 13));
        costHelpLabel.setForeground(new java.awt.Color(0x3E516A));
        backButton.setText("← Back");
        submitButton.setText("Mark Resolved");
        submitButton.setBackground(new java.awt.Color(0x0A52B0));
        submitButton.setForeground(new java.awt.Color(0xFFFFFF));
        submitButton.setFont(new java.awt.Font("Dialog", 1, 13));
        submitButton.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18, 18, 18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(ticketLabel, -2, -1, -2)
                        .addComponent(costLabel, -2, -1, -2)
                        .addComponent(costField, 340, 430, 32767)
                        .addComponent(costHelpLabel, -2, -1, -2))
                    .addGap(18, 18, 18))
                .addGroup(layout.createSequentialGroup()
                    .addGap(18, 18, 18)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(backButton, -2, -1, -2)
                        .addGap(0, 0, 32767)
                        .addComponent(submitButton, -2, -1, -2))
                    .addGap(18, 18, 18)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(ticketLabel, -2, -1, -2)
                            .addGap(14, 14, 14)
                            .addComponent(costLabel, -2, -1, -2)
                            .addGap(5, 5, 5)
                            .addComponent(costField, -2, 32, -2)
                            .addGap(6, 6, 6)
                            .addComponent(costHelpLabel, -2, -1, -2))
                        .addGap(17, 17, 17)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(backButton, -2, 32, -2)
                            .addComponent(submitButton, -2, 32, -2)))
                    .addGap(16, 16, 16)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel ticketLabel;
    javax.swing.JLabel costLabel;
    javax.swing.JTextField costField;
    javax.swing.JLabel costHelpLabel;
    javax.swing.JButton backButton;
    javax.swing.JButton submitButton;
    // End of variables declaration//GEN-END:variables
}
