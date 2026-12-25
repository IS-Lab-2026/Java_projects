package com.mycompany.parking;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class removevehicleframe extends JFrame {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final maindashboardframe parentFrame;

    private JComboBox<String> cmbSearchBy;
    private JTextField txtQuery;
    private JButton btnFind;
    private JTextArea txtSummary;
    private JButton btnBack;
    private JButton btnExit;
    private JButton btnConfirmRemoval;

    public removevehicleframe() {
        this(null);
    }

    public removevehicleframe(maindashboardframe parentFrame) {
        this.parentFrame = parentFrame;
        setTitle("PARKEASE - Remove / Check Out Vehicle");
        setSize(560, 390);
        setLocationRelativeTo(parentFrame != null ? parentFrame : null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToDashboard();
            }
        });
    }

    private void returnToDashboard() {
        if (parentFrame != null) {
            parentFrame.setLocationRelativeTo(this);
            parentFrame.setVisible(true);
            parentFrame.toFront();
        } else {
            maindashboardframe dash = new maindashboardframe();
            dash.setLocationRelativeTo(this);
            dash.setVisible(true);
        }
        this.dispose();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.setBackground(new Color(241, 245, 249));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(8, 53, 130));
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel lblTitle = new JLabel("Remove / Check Out Vehicle", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);

        JPanel searchPanel = new JPanel(new GridLayout(1, 4, 8, 8));
        searchPanel.setOpaque(false);
        cmbSearchBy = new JComboBox<>(new String[]{"Plate Number", "Slot Number"});
        txtQuery = new JTextField();
        btnFind = new JButton("Find Vehicle");
        btnFind.setBackground(new Color(255, 255, 204));
        btnFind.addActionListener(e -> findVehicle());

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(cmbSearchBy);
        searchPanel.add(txtQuery);
        searchPanel.add(btnFind);
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        txtSummary = new JTextArea(8, 30);
        txtSummary.setEditable(false);
        txtSummary.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(txtSummary);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Vehicle Summary"));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        root.add(centerPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        btnBack = new JButton("Back to Dashboard");
        btnBack.setBackground(new Color(204, 255, 204));
        btnBack.addActionListener(e -> returnToDashboard());

        btnExit = new JButton("Exit");
        btnExit.setBackground(new Color(204, 255, 204));
        btnExit.addActionListener(e -> exitApplication());

        btnConfirmRemoval = new JButton("Confirm Removal");
        btnConfirmRemoval.setBackground(new Color(204, 255, 204));
        btnConfirmRemoval.addActionListener(e -> confirmRemoval());

        footer.add(btnBack);
        footer.add(btnExit);
        footer.add(btnConfirmRemoval);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void exitApplication() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to exit the application?",
            "Confirm Exit",
            JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private long calculateTierFee(long minutes) {
        if (minutes <= 60L) {
            return 500L;
        }
        if (minutes <= 180L) {
            return 1200L;
        }
        if (minutes <= 360L) {
            return 2000L;
        }
        return 3500L;
    }

    private double calculateFee(LocalDateTime timeIn, LocalDateTime timeOut, String vehicleType) {
        if (timeIn == null || timeOut == null || timeOut.isBefore(timeIn)) {
            return 0.0;
        }

        long totalMinutes = Math.max(1L, Duration.between(timeIn, timeOut).toMinutes());
        if (totalMinutes <= 1440L) {
            return calculateTierFee(totalMinutes);
        }

        long fullDays = totalMinutes / 1440L;
        long remainderMinutes = totalMinutes % 1440L;
        long extraFee = remainderMinutes > 0L ? calculateTierFee(remainderMinutes) : 0L;
        return (fullDays * 3500L) + extraFee;
    }

    private void findVehicle() {
        String query = txtQuery.getText().trim().toUpperCase();
        String searchBy = (String) cmbSearchBy.getSelectedItem();

        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a " + searchBy + " to search.",
                "Missing Input",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Object[] vehicle = new ParkingDAO().findActiveVehicle(searchBy, query);
            if (vehicle == null) {
                txtSummary.setText("");
                JOptionPane.showMessageDialog(
                    this,
                    "No currently parked vehicle found for " + searchBy + ": " + query,
                    "Not Found",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            txtSummary.setText(
                "Status       : PARKED\n"
                + "Plate Number : " + vehicle[1] + "\n"
                + "Owner Name   : " + vehicle[2] + "\n"
                + "Vehicle Type : " + vehicle[3] + "\n"
                + "Slot Number  : " + vehicle[4] + "\n"
                + "Time In      : " + vehicle[5]
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Database error:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void confirmRemoval() {
        String query = txtQuery.getText().trim().toUpperCase();
        String searchBy = (String) cmbSearchBy.getSelectedItem();

        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a " + searchBy + " before confirming removal.",
                "Missing Input",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            ParkingDAO dao = new ParkingDAO();
            Object[] vehicle = dao.findActiveVehicle(searchBy, query);
            if (vehicle == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "No active parked vehicle matches " + searchBy + ": " + query,
                    "Not Found",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            LocalDateTime timeIn = LocalDateTime.parse(String.valueOf(vehicle[5]), DATE_TIME_FORMAT);
            LocalDateTime now = LocalDateTime.now();

            long totalMinutes = Math.max(0L, Duration.between(timeIn, now).toMinutes());
            long hours = totalMinutes / 60;
            long minutes = totalMinutes % 60;
            double amountDue = calculateFee(timeIn, now, String.valueOf(vehicle[3]));
            String formattedAmount = String.format("%,.0f RWF", amountDue);

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Plate       : " + vehicle[1] + " (Slot " + vehicle[4] + ")\n"
                + "Vehicle Type: " + vehicle[3] + "\n"
                + "Duration    : " + hours + "h " + minutes + "m\n"
                + "Amount Due  : " + formattedAmount + "\n\n"
                + "Confirm check-out?",
                "Confirm Vehicle Removal",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                String timeOut = now.format(DATE_TIME_FORMAT);

                if (dao.checkOutVehicle(searchBy, query, now, amountDue)) {
                    txtSummary.setText(
                        "Status       : CHECKED_OUT\n"
                        + "Plate Number : " + vehicle[1] + "\n"
                        + "Owner Name   : " + vehicle[2] + "\n"
                        + "Vehicle Type : " + vehicle[3] + "\n"
                        + "Slot Number  : " + vehicle[4] + "\n"
                        + "Time In      : " + vehicle[5] + "\n"
                        + "Time Out     : " + timeOut + "\n"
                        + "Duration     : " + hours + "h " + minutes + "m\n"
                        + "Amount Paid  : " + formattedAmount
                    );
                    JOptionPane.showMessageDialog(
                        this,
                        "Vehicle (" + vehicle[1] + ") checked out at " + timeOut
                        + "\nDuration: " + hours + "h " + minutes + "m"
                        + "\nAmount Paid: " + formattedAmount,
                        "Removed",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    txtQuery.setText("");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Database error during check-out:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new removevehicleframe().setVisible(true));
    }
}