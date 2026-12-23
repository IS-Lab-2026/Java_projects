/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parking;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class parkvehicleframe extends JFrame {

    private static final int SLOTS_PER_TYPE = 100;

    private final maindashboardframe parentFrame;

    private JTextField txtPlateNumber;
    private JTextField txtOwnerName;
    private JComboBox<String> cmbVehicleType;
    private JComboBox<String> cmbSlotNumber;
    private JButton btnSavePark;
    private JButton btnBack;
    private JButton btnExit;

    public parkvehicleframe() {
        this(null);
    }

    public parkvehicleframe(maindashboardframe parentFrame) {
        this.parentFrame = parentFrame;
        setTitle("PARKEASE - Park Vehicle");
        setSize(480, 320);
        setLocationRelativeTo(parentFrame != null ? parentFrame : null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToDashboard();
            }
        });

        addWindowFocusListener(new WindowFocusListener() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                updateSlotOptions();
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
            }
        });

        updateSlotOptions();
    }

    private void returnToDashboard() {
        if (parentFrame != null) {
            parentFrame.setLocationRelativeTo(this);
            parentFrame.setVisible(true);
            parentFrame.toFront();
        } else {
            maindashboardframe main = new maindashboardframe();
            main.setLocationRelativeTo(this);
            main.setVisible(true);
        }
        dispose();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header matching PARKEASE blue theme
        JLabel lblHeader = new JLabel("Park New Vehicle", SwingConstants.CENTER);
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblHeader.setForeground(Color.WHITE);
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 51, 128));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.add(lblHeader, BorderLayout.CENTER);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form fields
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        txtPlateNumber = new JTextField();
        txtOwnerName = new JTextField();
        cmbVehicleType = new JComboBox<>(new String[]{"Car", "Motorcycle", "SUV", "Truck", "BUS"});
        cmbSlotNumber = new JComboBox<>();

        cmbVehicleType.addActionListener(e -> updateSlotOptions());

        formPanel.add(new JLabel("Plate Number:"));
        formPanel.add(txtPlateNumber);
        formPanel.add(new JLabel("Owner Name:"));
        formPanel.add(txtOwnerName);
        formPanel.add(new JLabel("Vehicle Type:"));
        formPanel.add(cmbVehicleType);
        formPanel.add(new JLabel("Parking Slot:"));
        formPanel.add(cmbSlotNumber);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnSavePark = new JButton("Park Vehicle");
        btnBack = new JButton("Back to Dashboard");
        btnExit = new JButton("Exit");

        btnSavePark.addActionListener(e -> saveParkedVehicle());
        btnBack.addActionListener(e -> returnToDashboard());
        btnExit.addActionListener(e -> exitApplication());

        buttonPanel.add(btnBack);
        buttonPanel.add(btnExit);
        buttonPanel.add(btnSavePark);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private String getPrefixForType(String type) {
        if (type == null) {
            return "CAR";
        }
        return switch (type.trim().toUpperCase()) {
            case "CAR" -> "CAR";
            case "MOTORCYCLE", "MOTO" -> "MOTO";
            case "SUV" -> "SUV";
            case "TRUCK" -> "TRUCK";
            case "BUS" -> "BUS";
            default -> "SLOT";
        };
    }

    private void updateSlotOptions() {
        String selectedType = (String) cmbVehicleType.getSelectedItem();
        String prefix = getPrefixForType(selectedType);

        Set<String> occupiedSlots = new HashSet<>();
        ParkingDAO dao = null;
        try {
            dao = new ParkingDAO();
            for (Object[] row : dao.getActiveVehicles(null)) {
                if (row != null && row.length > 3 && row[3] != null) {
                    occupiedSlots.add(String.valueOf(row[3]).trim().toUpperCase());
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (int i = 1; i <= SLOTS_PER_TYPE; i++) {
            String slotCode = String.format("%s_%03d", prefix, i);
            boolean isOccupied = occupiedSlots.contains(slotCode);
            if (!isOccupied && dao != null) {
                try {
                    isOccupied = dao.isSlotOccupied(slotCode);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            if (!isOccupied) {
                model.addElement(slotCode);
            }
        }
        cmbSlotNumber.setModel(model);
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

    private void saveParkedVehicle() {
        String plate = txtPlateNumber.getText().trim().toUpperCase();
        String owner = txtOwnerName.getText().trim();
        String type = (String) cmbVehicleType.getSelectedItem();
        String slot = cmbSlotNumber.getSelectedItem() == null
                ? ""
                : cmbSlotNumber.getSelectedItem().toString().trim().toUpperCase();

        if (plate.isEmpty() || slot.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a Plate Number and select an available Parking Slot.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String timeIn = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try {
            ParkingDAO dao = new ParkingDAO();

            if (dao.isPlateCurrentlyParked(plate)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Vehicle with plate " + plate + " is already parked.",
                    "Duplicate Vehicle",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (dao.isSlotOccupied(slot)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Parking slot " + slot + " is currently occupied.",
                    "Slot Unavailable",
                    JOptionPane.WARNING_MESSAGE
                );
                updateSlotOptions();
                return;
            }

            boolean inserted = dao.parkVehicle(plate, owner, type, slot);
            if (!inserted) {
                JOptionPane.showMessageDialog(
                    this,
                    "Could not save vehicle to the database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Database error while parking vehicle:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "Vehicle Parked Successfully!\n\n"
            + "Plate: " + plate + "\n"
            + "Owner: " + (owner.isEmpty() ? "N/A" : owner) + "\n"
            + "Type: " + type + "\n"
            + "Slot: " + slot + "\n"
            + "Time In: " + timeIn,
            "Success",
            JOptionPane.INFORMATION_MESSAGE
        );

        // Clear inputs and remove the newly occupied slot from the dropdown
        txtPlateNumber.setText("");
        txtOwnerName.setText("");
        updateSlotOptions();
    }
}