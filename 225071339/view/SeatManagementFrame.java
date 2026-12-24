
package moviebookingsystem.view;

import moviebookingsystem.dao.SeatDao;
import moviebookingsystem.model.Seat;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SeatManagementFrame extends JFrame {

    private JTable seatTable;
    private JTextField hallIdField;
    private JTextField seatNumberField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton backButton;

    private SeatDao seatDao = new SeatDao();
    private DefaultTableModel tableModel;

    public SeatManagementFrame() {

        setTitle("Seat Management");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // TABLE
        String[] columns = {"Seat ID", "Hall ID", "Seat Number"};

        tableModel = new DefaultTableModel(columns, 0);
        seatTable = new JTable(tableModel);

        loadSeats();

        JScrollPane scrollPane = new JScrollPane(seatTable);

        // INPUT FIELDS
        hallIdField = new JTextField(15);
        seatNumberField = new JTextField(15);

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        inputPanel.add(new JLabel("Hall ID:"));
        inputPanel.add(hallIdField);

        inputPanel.add(new JLabel("Seat Number:"));
        inputPanel.add(seatNumberField);

        // BUTTONS
        addButton = new JButton("Add Seat");
        updateButton = new JButton("Update Seat");
        deleteButton = new JButton("Delete Seat");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ADD SEAT
        addButton.addActionListener(e -> {
            try {
                int hallId = Integer.parseInt(hallIdField.getText().trim());
                String seatNumber = seatNumberField.getText().trim();

                if (seatNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please enter the seat number.");
                    return;
                }

                Seat seat = new Seat(0, hallId, seatNumber);

                if (seatDao.addSeat(seat)) {
                    JOptionPane.showMessageDialog(this,
                            "Seat added successfully!");
                    loadSeats();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to add seat. Check that the Hall ID exists.");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid Hall ID.");
            }
        });

        // UPDATE SEAT
        updateButton.addActionListener(e -> {
            int row = seatTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a seat to update.");
                return;
            }

            try {
                int seatId = (int) tableModel.getValueAt(row, 0);
                int hallId = Integer.parseInt(hallIdField.getText().trim());
                String seatNumber = seatNumberField.getText().trim();

                if (seatNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please enter the seat number.");
                    return;
                }

                Seat seat = new Seat(seatId, hallId, seatNumber);

                if (seatDao.updateSeat(seat)) {
                    JOptionPane.showMessageDialog(this,
                            "Seat updated successfully!");
                    loadSeats();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to update seat.");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid Hall ID.");
            }
        });

        // DELETE SEAT
        deleteButton.addActionListener(e -> {
            int row = seatTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a seat to delete.");
                return;
            }

            int seatId = (int) tableModel.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this seat?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                if (seatDao.deleteSeat(seatId)) {
                    JOptionPane.showMessageDialog(this,
                            "Seat deleted successfully!");
                    loadSeats();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete seat.");
                }
            }
        });

        // SELECT SEAT
        seatTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = seatTable.getSelectedRow();

                if (row != -1) {
                    hallIdField.setText(
                            tableModel.getValueAt(row, 1).toString());

                    seatNumberField.setText(
                            tableModel.getValueAt(row, 2).toString());
                }
            }
        });

        // BACK BUTTON
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
    }

    // LOAD SEATS
    private void loadSeats() {
        tableModel.setRowCount(0);

        List<Seat> seats = seatDao.getAllSeats();

        for (Seat seat : seats) {
            Object[] row = {
                seat.getSeatId(),
                seat.getHallId(),
                seat.getSeatNumber()
            };

            tableModel.addRow(row);
        }
    }

    // CLEAR FIELDS
    private void clearFields() {
        hallIdField.setText("");
        seatNumberField.setText("");
    }
}
