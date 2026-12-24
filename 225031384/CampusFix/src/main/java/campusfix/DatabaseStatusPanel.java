package campusfix;

import java.awt.Color;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import javax.swing.Timer;

public final class DatabaseStatusPanel extends javax.swing.JPanel {
    private static final Color CONNECTED = new Color(0x0D6835);
    private static final Color DISCONNECTED = new Color(0xA12622);

    private final Timer monitor = new Timer(5000, event -> refreshConnection());
    private SwingWorker<Boolean, Void> connectionCheck;

    public DatabaseStatusPanel() {
        initComponents();
        refreshButton.setVisible(false);
        refreshButton.addActionListener(event -> refreshConnection());
    }

    void startMonitoring() {
        monitor.start();
        refreshConnection();
    }

    void stopMonitoring() {
        monitor.stop();
        if (connectionCheck != null) {
            connectionCheck.cancel(true);
            connectionCheck = null;
        }
    }

    private void refreshConnection() {
        if (connectionCheck != null) {
            return;
        }
        refreshButton.setEnabled(false);
        connectionCheck = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return DatabaseConnection.isAvailable();
            }

            @Override
            protected void done() {
                if (connectionCheck != this) {
                    return;
                }
                connectionCheck = null;
                boolean connected;
                try {
                    connected = get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    connected = false;
                } catch (ExecutionException ex) {
                    connected = false;
                }
                statusLabel.setText(connected ? "Database connected" : "Database disconnected");
                statusLabel.setForeground(connected ? CONNECTED : DISCONNECTED);
                refreshButton.setEnabled(!connected);
                refreshButton.setVisible(!connected);
            }
        };
        connectionCheck.execute();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        statusLabel = new javax.swing.JLabel();
        refreshButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(0xE9EEF5));
        statusLabel.setText("Checking database connection…");
        statusLabel.setForeground(new java.awt.Color(0x3E516A));
        refreshButton.setText("Refresh");
        refreshButton.setToolTipText("Check the database connection now");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(24)
                    .addComponent(statusLabel)
                    .addGap(12)
                    .addComponent(refreshButton)
                    .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(5)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(statusLabel, -2, 27, -2)
                        .addComponent(refreshButton, -2, 27, -2))
                    .addGap(8))
        );
    }//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    javax.swing.JLabel statusLabel;
    javax.swing.JButton refreshButton;
    // End of variables declaration//GEN-END:variables
}
