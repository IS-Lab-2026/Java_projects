package campusfix;

public final class AssignmentPanel extends javax.swing.JPanel {
    public AssignmentPanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        ticketLabel = new javax.swing.JLabel();
        technicianLabel = new javax.swing.JLabel();
        technicianField = new javax.swing.JTextField();
        statusLabel = new javax.swing.JLabel();
        statusBox = new javax.swing.JComboBox<>();
        backButton = new javax.swing.JButton();
        submitButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xFFFFFF));
        ticketLabel.setText("Selected ticket");
        ticketLabel.setFont(new java.awt.Font("Dialog", 1, 17));
        ticketLabel.setForeground(new java.awt.Color(0x0C2347));
        technicianLabel.setText("Technician");
        technicianLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        technicianLabel.setForeground(new java.awt.Color(0x0C2347));
        technicianField.setColumns(30);
        statusLabel.setText("Status");
        statusLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        statusLabel.setForeground(new java.awt.Color(0x0C2347));
        statusBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Open", "In Progress"}));
        backButton.setText("← Back");
        submitButton.setText("Save Changes");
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
                        .addComponent(technicianLabel, -2, -1, -2)
                        .addComponent(technicianField, 340, 430, 32767)
                        .addComponent(statusLabel, -2, -1, -2)
                        .addComponent(statusBox, 340, 430, 32767))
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
                            .addComponent(technicianLabel, -2, -1, -2)
                            .addGap(5, 5, 5)
                            .addComponent(technicianField, -2, 32, -2)
                            .addGap(10, 10, 10)
                            .addComponent(statusLabel, -2, -1, -2)
                            .addGap(5, 5, 5)
                            .addComponent(statusBox, -2, 32, -2))
                        .addGap(17, 17, 17)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(backButton, -2, 32, -2)
                            .addComponent(submitButton, -2, 32, -2)))
                    .addGap(16, 16, 16)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel ticketLabel;
    javax.swing.JLabel technicianLabel;
    javax.swing.JTextField technicianField;
    javax.swing.JLabel statusLabel;
    javax.swing.JComboBox<String> statusBox;
    javax.swing.JButton backButton;
    javax.swing.JButton submitButton;
    // End of variables declaration//GEN-END:variables
}
