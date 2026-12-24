package campusfix;

public final class ReportFaultPanel extends javax.swing.JPanel {
    public ReportFaultPanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        locationLabel = new javax.swing.JLabel();
        locationField = new javax.swing.JTextField();
        categoryLabel = new javax.swing.JLabel();
        categoryBox = new javax.swing.JComboBox<>();
        urgencyLabel = new javax.swing.JLabel();
        urgencyBox = new javax.swing.JComboBox<>();
        descriptionLabel = new javax.swing.JLabel();
        descriptionScroll = new javax.swing.JScrollPane();
        descriptionArea = new javax.swing.JTextArea();
        backButton = new javax.swing.JButton();
        submitButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xFFFFFF));
        locationLabel.setText("Building / room");
        locationLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        locationLabel.setForeground(new java.awt.Color(0x0C2347));
        locationField.setColumns(28);
        categoryLabel.setText("Category");
        categoryLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        categoryLabel.setForeground(new java.awt.Color(0x0C2347));
        categoryBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Computer / ICT", "Electrical", "Furniture", "Plumbing", "Building", "Other"}));
        urgencyLabel.setText("Urgency");
        urgencyLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        urgencyLabel.setForeground(new java.awt.Color(0x0C2347));
        urgencyBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Low", "Medium", "High", "Critical"}));
        descriptionLabel.setText("Description");
        descriptionLabel.setFont(new java.awt.Font("Dialog", 1, 14));
        descriptionLabel.setForeground(new java.awt.Color(0x0C2347));
        descriptionScroll.setViewportView(descriptionArea);
        descriptionArea.setColumns(30);
        descriptionArea.setRows(5);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        backButton.setText("← Back");
        submitButton.setText("Submit Fault");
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
                        .addComponent(locationLabel, -2, -1, -2)
                        .addComponent(locationField, 340, 430, 32767)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(categoryLabel, -2, -1, -2)
                                .addComponent(categoryBox, 150, 200, 32767))
                            .addGap(10, 10, 10)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(urgencyLabel, -2, -1, -2)
                                .addComponent(urgencyBox, 150, 200, 32767)))
                        .addComponent(descriptionLabel, -2, -1, -2)
                        .addComponent(descriptionScroll, 340, 430, 32767))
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
                            .addComponent(locationLabel, -2, -1, -2)
                            .addGap(5, 5, 5)
                            .addComponent(locationField, -2, 32, -2)
                            .addGap(12, 12, 12)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                                .addComponent(categoryLabel, -2, -1, -2)
                                .addComponent(urgencyLabel, -2, -1, -2))
                            .addGap(5, 5, 5)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                                .addComponent(categoryBox, -2, 32, -2)
                                .addComponent(urgencyBox, -2, 32, -2))
                            .addGap(12, 12, 12)
                            .addComponent(descriptionLabel, -2, -1, -2)
                            .addGap(5, 5, 5)
                            .addComponent(descriptionScroll, 80, 105, 32767))
                        .addGap(17, 17, 17)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(backButton, -2, 32, -2)
                            .addComponent(submitButton, -2, 32, -2)))
                    .addGap(16, 16, 16)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel locationLabel;
    javax.swing.JTextField locationField;
    javax.swing.JLabel categoryLabel;
    javax.swing.JComboBox<String> categoryBox;
    javax.swing.JLabel urgencyLabel;
    javax.swing.JComboBox<String> urgencyBox;
    javax.swing.JLabel descriptionLabel;
    javax.swing.JScrollPane descriptionScroll;
    javax.swing.JTextArea descriptionArea;
    javax.swing.JButton backButton;
    javax.swing.JButton submitButton;
    // End of variables declaration//GEN-END:variables
}
