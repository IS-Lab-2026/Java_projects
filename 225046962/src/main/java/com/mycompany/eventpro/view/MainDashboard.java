/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.eventpro.view;

/**
 *
 * @author D amour
 */
public class MainDashboard extends javax.swing.JFrame {
    // Shared booking state across all steps
    public final com.mycompany.eventpro.model.BookingData sharedData =
            new com.mycompany.eventpro.model.BookingData();

    public void showScreen(javax.swing.JFrame stepFrame, int activeStep) {
        pnlMainStage.removeAll();
        pnlMainStage.setLayout(new java.awt.BorderLayout());
        pnlMainStage.add(stepFrame.getContentPane(), java.awt.BorderLayout.CENTER);
        pnlMainStage.revalidate();
        pnlMainStage.repaint();
        highlightStep(activeStep);
        String[] stepTitles = {
            "",
            "Client & Event Profile",
            "Venue & Capacity",
            "Equipment & Catering",
            "Quote & Summary"
        };
        if (activeStep >= 1 && activeStep < stepTitles.length) {
            lblBreadcrumb.setText("Dashboard  >  New Booking  >  " + stepTitles[activeStep]);
        }
    }

    public MainDashboard() {
        this("Guest", "Guest");
    }

   public MainDashboard(String username, String role) {
        initComponents();
//        setSize(1080, 650);
        setLocationRelativeTo(null);
        installStepperPanel(1);
        sharedData.loggedInUser = (username != null && !username.isEmpty()) ? username : "Guest";
        sharedData.userRole = (role != null && !role.isEmpty()) ? role : "Staff";
        updateHeaderUserBadge();
        showScreen(new Event_Profile(this), 1);
    }

    void updateHeaderUserBadge() {
         lblUserBadge.setText("  " + sharedData.userRole + ": " + sharedData.loggedInUser + "  |  Kigali, Rwanda  ");
    
    }
   private StepTrackerPanel stepTrackerPanel;

    private void installStepperPanel(int initialStep) {
        stepTrackerPanel = new StepTrackerPanel();
        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.setBackground(new java.awt.Color(22, 33, 50));
        jPanel1.setPreferredSize(new java.awt.Dimension(225, 520));
        jPanel1.add(stepTrackerPanel, java.awt.BorderLayout.CENTER);
        stepTrackerPanel.setActiveStep(initialStep);
        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private void highlightStep(int activeStep) {
        if (stepTrackerPanel == null) {
            installStepperPanel(activeStep);
        } else {
            stepTrackerPanel.setActiveStep(activeStep);
        }
    }

    private static class StepTrackerPanel extends javax.swing.JPanel {
        private int activeStep = 1;
        private final String[] titles = {
            "Client & Event Profile",
            "Venue & Capacity",
            "Equipment & Catering",
            "Quote & Summary"
        };

        StepTrackerPanel() {
            setBackground(new java.awt.Color(22, 33, 50));
        }

        void setActiveStep(int step) {
            this.activeStep = Math.max(1, Math.min(4, step));
            repaint();
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

            int circleDiameter = 24;
            int circleX = 22;
            int centerX = circleX + circleDiameter / 2;
            int startY = 34;
            int rowGap = 86;

            for (int i = 0; i < titles.length; i++) {
                int stepNum = i + 1;
                int topY = startY + i * rowGap;
                int centerY = topY + circleDiameter / 2;

                if (i < titles.length - 1) {
                    int nextTopY = startY + (i + 1) * rowGap;
                    boolean lineCompleted = stepNum < activeStep;
                    g2.setStroke(new java.awt.BasicStroke(2.5f));
                    g2.setColor(lineCompleted
                            ? new java.awt.Color(34, 197, 94)
                            : new java.awt.Color(51, 65, 85));
                    g2.drawLine(centerX, topY + circleDiameter + 3, centerX, nextTopY - 3);
                }

                if (stepNum < activeStep) {
                    g2.setColor(new java.awt.Color(34, 197, 94));
                    g2.fillOval(circleX, topY, circleDiameter, circleDiameter);

                    g2.setColor(java.awt.Color.WHITE);
                    g2.setStroke(new java.awt.BasicStroke(2.2f,
                            java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    g2.drawLine(circleX + 6, centerY, circleX + 10, centerY + 4);
                    g2.drawLine(circleX + 10, centerY + 4, circleX + 18, centerY - 5);
                } else if (stepNum == activeStep) {
                    g2.setColor(new java.awt.Color(30, 58, 138));
                    g2.fillOval(circleX - 3, topY - 3, circleDiameter + 6, circleDiameter + 6);

                    g2.setColor(new java.awt.Color(59, 130, 246));
                    g2.fillOval(circleX, topY, circleDiameter, circleDiameter);

                    g2.setColor(java.awt.Color.WHITE);
                    g2.fillOval(centerX - 4, centerY - 4, 8, 8);
                } else {
                    g2.setColor(new java.awt.Color(30, 41, 59));
                    g2.fillOval(circleX, topY, circleDiameter, circleDiameter);

                    g2.setColor(new java.awt.Color(100, 116, 139));
                    g2.setStroke(new java.awt.BasicStroke(1.5f));
                    g2.drawOval(circleX, topY, circleDiameter, circleDiameter);

                    g2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
                    g2.setColor(new java.awt.Color(148, 163, 184));
                    String numText = String.valueOf(stepNum);
                    int textW = g2.getFontMetrics().stringWidth(numText);
                    g2.drawString(numText, centerX - textW / 2, centerY + 4);
                }

                int textX = circleX + circleDiameter + 14;
                g2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
                if (stepNum < activeStep) {
                    g2.setColor(java.awt.Color.WHITE);
                } else if (stepNum == activeStep) {
                    g2.setColor(new java.awt.Color(147, 197, 253));
                } else {
                    g2.setColor(new java.awt.Color(148, 163, 184));
                }
                g2.drawString(titles[i], textX, topY + 11);

                g2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
                if (stepNum < activeStep) {
                    g2.setColor(new java.awt.Color(74, 222, 128));
                    g2.drawString("Completed", textX, topY + 26);
                } else if (stepNum == activeStep) {
                    g2.setColor(new java.awt.Color(96, 165, 250));
                    g2.drawString("Active", textX, topY + 26);
                } else {
                    g2.setColor(new java.awt.Color(100, 116, 139));
                    g2.drawString("Upcoming", textX, topY + 26);
                }
            }

            g2.dispose();
        }
    }

    /**
     * Creates new form MainDashboard
     */
   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTree1 = new javax.swing.JTree();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblBreadcrumb = new javax.swing.JLabel();
        lblUserBadge = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblStep1 = new javax.swing.JLabel();
        lblStep2 = new javax.swing.JLabel();
        lblStep3 = new javax.swing.JLabel();
        lblStep4 = new javax.swing.JLabel();
        pnlMainStage = new javax.swing.JPanel();

        jScrollPane1.setViewportView(jTree1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel3.setBackground(new java.awt.Color(30, 41, 59));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("EVENTPRO KIGALI — Event & Equipment Booking System");

        lblBreadcrumb.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblBreadcrumb.setForeground(new java.awt.Color(255, 255, 255));

        lblUserBadge.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblUserBadge.setForeground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblBreadcrumb, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblUserBadge, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblUserBadge, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblBreadcrumb, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(24, 33, 47));

        lblStep1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStep1.setForeground(new java.awt.Color(255, 255, 255));
        lblStep1.setText("1. Client & Event Profile");

        lblStep2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStep2.setForeground(new java.awt.Color(255, 255, 255));
        lblStep2.setText("2. Venue & Capacity");

        lblStep3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStep3.setForeground(new java.awt.Color(255, 255, 255));
        lblStep3.setText("3. Equipment & Catering");

        lblStep4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStep4.setForeground(new java.awt.Color(255, 255, 255));
        lblStep4.setText("4. Quote & Summary");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblStep1, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(43, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStep2, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStep3, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(lblStep4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblStep1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblStep2)
                .addGap(18, 18, 18)
                .addComponent(lblStep3)
                .addGap(18, 18, 18)
                .addComponent(lblStep4)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlMainStage.setLayout(new java.awt.CardLayout());

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlMainStage, javax.swing.GroupLayout.PREFERRED_SIZE, 483, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(82, Short.MAX_VALUE))
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlMainStage, javax.swing.GroupLayout.PREFERRED_SIZE, 354, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 55, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Open Login first when MainDashboard is launched */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Login().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTree jTree1;
    private javax.swing.JLabel lblBreadcrumb;
    private javax.swing.JLabel lblStep1;
    private javax.swing.JLabel lblStep2;
    private javax.swing.JLabel lblStep3;
    private javax.swing.JLabel lblStep4;
    private javax.swing.JLabel lblUserBadge;
    private javax.swing.JPanel pnlMainStage;
    // End of variables declaration//GEN-END:variables

//    private String formatRoleLabel(String userRole) {
//        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
//    }
private String formatRoleLabel(String userRole) {
        if (userRole != null && userRole.trim().equalsIgnoreCase("Admin")) {
            return "Admin";
        }
        return "Guest";
    }
}
