package queuesystem;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

/** View: only shows things and passes user actions to the controller. */
public class MainFrame extends javax.swing.JFrame implements QueueView {
    private final QueueController controller;
    private final Runnable onLogout;
    private final boolean visitor;
    private javax.swing.Timer idle;

    public MainFrame(QueueController controller, User user, Runnable onLogout) {
        this.controller = controller;
        this.onLogout = onLogout;
        this.visitor = !user.isStaff();
        initComponents();
        controller.setUser(user);
        controller.setView(this);
        if (visitor) {
            // Visitors only get the ticket page.
            tabs.remove(displayPanel);
            tabs.remove(deskPanel);
            tabs.remove(reportPanel);
            logoutButton.setText("Done");
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        } else {
            // Staff may look at the ticket page but cannot issue tickets.
            generalButton.setEnabled(false);
            priorityButton.setEnabled(false);
            specializedButton.setEnabled(false);
            pagerBox.setEnabled(false);
            // Staff work at their own counter.
            controller.selectCounter(user.getCounter() - 1);
            counterBox.setSelectedIndex(user.getCounter() - 1);
            counterBox.setEnabled(false);
            setTitle(getTitle() + " - " + user.getUsername());
        }
        setSize(760, 520);
        setLocationRelativeTo(null);
    }

    private void logout() {
        if (idle != null) idle.stop();
        onLogout.run();
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabs = new javax.swing.JTabbedPane();
        kioskPanel = new javax.swing.JPanel();
        kioskPanel.setLayout(new java.awt.BorderLayout());
        serviceButtons = new javax.swing.JPanel();
        serviceButtons.setLayout(new java.awt.GridLayout(1, 3));
        generalButton = new javax.swing.JButton();
        generalButton.setText("General");
        generalButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        generalButton.setBackground(new java.awt.Color(140, 200, 255));
        generalButton.addActionListener(this::generalButtonActionPerformed);
        serviceButtons.add(generalButton);
        priorityButton = new javax.swing.JButton();
        priorityButton.setText("<html><center>Priority<br><small>Elderly / urgent</small></center></html>");
        priorityButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        priorityButton.setBackground(new java.awt.Color(255, 170, 150));
        priorityButton.addActionListener(this::priorityButtonActionPerformed);
        serviceButtons.add(priorityButton);
        specializedButton = new javax.swing.JButton();
        specializedButton.setText("<html><center>Specialized<br><small>Documents / special process</small></center></html>");
        specializedButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        specializedButton.setBackground(new java.awt.Color(170, 230, 170));
        specializedButton.addActionListener(this::specializedButtonActionPerformed);
        serviceButtons.add(specializedButton);
        kioskPanel.add(serviceButtons, java.awt.BorderLayout.NORTH);
        ticketScroll = new javax.swing.JScrollPane();
        ticketArea = new javax.swing.JTextArea();
        ticketArea.setEditable(false);
        ticketArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 15));
        ticketScroll.setViewportView(ticketArea);
        kioskPanel.add(ticketScroll, java.awt.BorderLayout.CENTER);
        pagerBox = new javax.swing.JCheckBox();
        pagerBox.setText("Give visitor a smart pager");
        kioskPanel.add(pagerBox, java.awt.BorderLayout.SOUTH);
        tabs.addTab("Kiosk", kioskPanel);
        displayPanel = new javax.swing.JPanel();
        displayPanel.setLayout(new java.awt.GridLayout(3, 1));
        callLabel = new javax.swing.JLabel();
        callLabel.setText("Please wait / Veuillez patienter");
        callLabel.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 22));
        callLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        displayPanel.add(callLabel);
        countersPanel = new javax.swing.JPanel();
        countersPanel.setLayout(new java.awt.GridLayout(1, 3));
        counter1 = new javax.swing.JLabel();
        counter1.setText("---");
        counter1.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 40));
        counter1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        counter1.setBorder(javax.swing.BorderFactory.createTitledBorder("Counter 1"));
        countersPanel.add(counter1);
        counter2 = new javax.swing.JLabel();
        counter2.setText("---");
        counter2.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 40));
        counter2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        counter2.setBorder(javax.swing.BorderFactory.createTitledBorder("Counter 2"));
        countersPanel.add(counter2);
        counter3 = new javax.swing.JLabel();
        counter3.setText("---");
        counter3.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 40));
        counter3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        counter3.setBorder(javax.swing.BorderFactory.createTitledBorder("Counter 3 (Specialized)"));
        countersPanel.add(counter3);
        displayPanel.add(countersPanel);
        waitingScroll = new javax.swing.JScrollPane();
        waitingArea = new javax.swing.JTextArea();
        waitingArea.setEditable(false);
        waitingArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 15));
        waitingScroll.setViewportView(waitingArea);
        displayPanel.add(waitingScroll);
        tabs.addTab("Display", displayPanel);
        deskPanel = new javax.swing.JPanel();
        deskPanel.setLayout(new java.awt.BorderLayout());
        deskTop = new javax.swing.JPanel();
        deskTop.setLayout(new java.awt.GridLayout(2, 1));
        counterBox = new javax.swing.JComboBox<>();
        counterBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Counter 1", "Counter 2", "Counter 3" }));
        counterBox.addActionListener(this::counterBoxActionPerformed);
        deskTop.add(counterBox);
        nextButton = new javax.swing.JButton();
        nextButton.setText("NEXT");
        nextButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        nextButton.setBackground(new java.awt.Color(255, 220, 100));
        nextButton.addActionListener(this::nextButtonActionPerformed);
        deskTop.add(nextButton);
        deskPanel.add(deskTop, java.awt.BorderLayout.NORTH);
        deskLabel = new javax.swing.JLabel();
        deskLabel.setText("Counter free");
        deskLabel.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 30));
        deskLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        deskPanel.add(deskLabel, java.awt.BorderLayout.CENTER);
        feedbackPanel = new javax.swing.JPanel();
        feedbackPanel.setLayout(new java.awt.GridLayout(1, 4));
        happyButton = new javax.swing.JButton();
        happyButton.setText("Happy");
        happyButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        happyButton.addActionListener(this::happyButtonActionPerformed);
        feedbackPanel.add(happyButton);
        neutralButton = new javax.swing.JButton();
        neutralButton.setText("Neutral");
        neutralButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        neutralButton.addActionListener(this::neutralButtonActionPerformed);
        feedbackPanel.add(neutralButton);
        dissatisfiedButton = new javax.swing.JButton();
        dissatisfiedButton.setText("Dissatisfied");
        dissatisfiedButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        dissatisfiedButton.addActionListener(this::dissatisfiedButtonActionPerformed);
        feedbackPanel.add(dissatisfiedButton);
        noRatingButton = new javax.swing.JButton();
        noRatingButton.setText("No rating");
        noRatingButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        noRatingButton.addActionListener(this::noRatingButtonActionPerformed);
        feedbackPanel.add(noRatingButton);
        deskPanel.add(feedbackPanel, java.awt.BorderLayout.SOUTH);
        tabs.addTab("Staff Desk", deskPanel);
        reportPanel = new javax.swing.JPanel();
        reportPanel.setLayout(new java.awt.BorderLayout());
        reportScroll = new javax.swing.JScrollPane();
        reportArea = new javax.swing.JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 15));
        reportScroll.setViewportView(reportArea);
        reportPanel.add(reportScroll, java.awt.BorderLayout.CENTER);
        reportButton = new javax.swing.JButton();
        reportButton.setText("Refresh report");
        reportButton.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 18));
        reportButton.addActionListener(this::reportButtonActionPerformed);
        reportPanel.add(reportButton, java.awt.BorderLayout.SOUTH);
        tabs.addTab("Reports", reportPanel);
        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        logoutButton = new javax.swing.JButton();
        logoutButton.setText("Log out");
        logoutButton.addActionListener(this::logoutButtonActionPerformed);
        getContentPane().add(logoutButton, java.awt.BorderLayout.SOUTH);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Smart Offline Queue & Service Analytics System");
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void generalButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generalButtonActionPerformed
        controller.issue(0, pagerBox.isSelected());
        pagerBox.setSelected(false);
    }//GEN-LAST:event_generalButtonActionPerformed

    private void priorityButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_priorityButtonActionPerformed
        controller.issue(1, pagerBox.isSelected());
        pagerBox.setSelected(false);
    }//GEN-LAST:event_priorityButtonActionPerformed

    private void specializedButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_specializedButtonActionPerformed
        controller.issue(2, pagerBox.isSelected());
        pagerBox.setSelected(false);
    }//GEN-LAST:event_specializedButtonActionPerformed

    private void counterBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_counterBoxActionPerformed
        controller.selectCounter(counterBox.getSelectedIndex());
    }//GEN-LAST:event_counterBoxActionPerformed

    private void nextButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nextButtonActionPerformed
        controller.callNext();
    }//GEN-LAST:event_nextButtonActionPerformed

    private void happyButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_happyButtonActionPerformed
        controller.finish("Happy");
    }//GEN-LAST:event_happyButtonActionPerformed

    private void neutralButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_neutralButtonActionPerformed
        controller.finish("Neutral");
    }//GEN-LAST:event_neutralButtonActionPerformed

    private void dissatisfiedButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dissatisfiedButtonActionPerformed
        controller.finish("Dissatisfied");
    }//GEN-LAST:event_dissatisfiedButtonActionPerformed

    private void noRatingButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_noRatingButtonActionPerformed
        controller.finish("No rating");
    }//GEN-LAST:event_noRatingButtonActionPerformed

    private void reportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reportButtonActionPerformed
        controller.showReport();
    }//GEN-LAST:event_reportButtonActionPerformed

    private void logoutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutButtonActionPerformed
        logout();
    }//GEN-LAST:event_logoutButtonActionPerformed

    // ---- QueueView: the controller calls these to update the screen ----
    @Override
    public void showTicket(String text) {
        ticketArea.setText(text);
        if (visitor) { // return to the login screen after 15 seconds
            if (idle != null) idle.stop();
            idle = new javax.swing.Timer(15000, e -> logout());
            idle.setRepeats(false);
            idle.start();
        }
    }
    @Override public void showCall(String htmlText) { callLabel.setText(htmlText); }
    @Override
    public void showWaiting(String text) {
        waitingArea.setText(text);
        if (!visitor) { // staff cannot issue tickets, so their ticket page shows who is waiting
            ticketArea.setText("VISITORS WAITING (view only - staff cannot issue tickets)\n\n" + text);
        }
    }
    @Override public void showDesk(String text) { deskLabel.setText(text); }
    @Override public void showReport(String text) { reportArea.setText(text); }
    @Override public void showMessage(String text) { JOptionPane.showMessageDialog(this, text); }

    @Override
    public void showCounters(String[] numbers) {
        JLabel[] labels = {counter1, counter2, counter3};
        for (int i = 0; i < labels.length; i++) labels[i].setText(numbers[i]);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JPanel kioskPanel;
    private javax.swing.JPanel serviceButtons;
    private javax.swing.JButton generalButton;
    private javax.swing.JButton priorityButton;
    private javax.swing.JButton specializedButton;
    private javax.swing.JScrollPane ticketScroll;
    private javax.swing.JTextArea ticketArea;
    private javax.swing.JCheckBox pagerBox;
    private javax.swing.JPanel displayPanel;
    private javax.swing.JLabel callLabel;
    private javax.swing.JPanel countersPanel;
    private javax.swing.JLabel counter1;
    private javax.swing.JLabel counter2;
    private javax.swing.JLabel counter3;
    private javax.swing.JScrollPane waitingScroll;
    private javax.swing.JTextArea waitingArea;
    private javax.swing.JPanel deskPanel;
    private javax.swing.JPanel deskTop;
    private javax.swing.JComboBox<String> counterBox;
    private javax.swing.JButton nextButton;
    private javax.swing.JLabel deskLabel;
    private javax.swing.JPanel feedbackPanel;
    private javax.swing.JButton happyButton;
    private javax.swing.JButton neutralButton;
    private javax.swing.JButton dissatisfiedButton;
    private javax.swing.JButton noRatingButton;
    private javax.swing.JPanel reportPanel;
    private javax.swing.JScrollPane reportScroll;
    private javax.swing.JTextArea reportArea;
    private javax.swing.JButton reportButton;
    private javax.swing.JButton logoutButton;
    // End of variables declaration//GEN-END:variables
}
