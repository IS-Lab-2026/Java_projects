package campusfix;

public final class TicketDetailsPanel extends javax.swing.JPanel {
    public TicketDetailsPanel() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        detailsScroll = new javax.swing.JScrollPane();
        detailsArea = new javax.swing.JTextArea();
        backButton = new javax.swing.JButton();

        this.setBackground(new java.awt.Color(0xFFFFFF));
        detailsScroll.setViewportView(detailsArea);
        detailsArea.setText("Ticket details appear here.");
        detailsArea.setColumns(40);
        detailsArea.setRows(12);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        backButton.setText("← Back");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18, 18, 18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(detailsScroll, 360, 490, 32767))
                    .addGap(18, 18, 18))
                .addGroup(layout.createSequentialGroup()
                    .addGap(18, 18, 18)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(backButton, -2, -1, -2)
                        .addGap(0, 0, 32767))
                    .addGap(18, 18, 18)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(detailsScroll, 180, 280, 32767))
                        .addGap(17, 17, 17)
                        .addComponent(backButton, -2, 32, -2))
                    .addGap(16, 16, 16)));
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JScrollPane detailsScroll;
    javax.swing.JTextArea detailsArea;
    javax.swing.JButton backButton;
    // End of variables declaration//GEN-END:variables
}
