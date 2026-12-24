
package moviebookingsystem.view;

import moviebookingsystem.dao.BookingDao;
import moviebookingsystem.model.Booking;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookingFrame extends JFrame {

    private JTable bookingTable;
    private JButton confirmButton;
    private JButton cancelButton;
    private JButton backButton;

    private BookingDao bookingDao = new BookingDao();
    private DefaultTableModel tableModel;

    public BookingFrame() {

        setTitle("Booking Management");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // TABLE
        String[] columns = {
            "Booking ID", "Customer ID", "Showtime ID",
            "Booking Date", "Total Amount", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0);
        bookingTable = new JTable(tableModel);

        loadBookings();

        JScrollPane scrollPane = new JScrollPane(bookingTable);

        // BUTTONS
        confirmButton = new JButton("Confirm Booking");
        cancelButton = new JButton("Cancel Booking");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(backButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // CONFIRM BOOKING
        confirmButton.addActionListener(e -> updateBookingStatus("CONFIRMED"));

        // CANCEL BOOKING
        cancelButton.addActionListener(e -> updateBookingStatus("CANCELLED"));

        // BACK BUTTON
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
    }

    // LOAD BOOKINGS
    private void loadBookings() {

        tableModel.setRowCount(0);

        List<Booking> bookings = bookingDao.getAllBookings();

        for (Booking booking : bookings) {

            Object[] row = {
                booking.getBookingId(),
                booking.getUserId(),
                booking.getShowtimeId(),
                booking.getBookingDate(),
                booking.getTotalAmount(),
                booking.getBookingStatus()
            };

            tableModel.addRow(row);
        }
    }

    // UPDATE BOOKING STATUS
    private void updateBookingStatus(String status) {

        int row = bookingTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a booking first.");
            return;
        }

        int bookingId = (int) tableModel.getValueAt(row, 0);

        int userId = (int) tableModel.getValueAt(row, 1);

        int showtimeId = (int) tableModel.getValueAt(row, 2);

        java.sql.Timestamp bookingDate =
                (java.sql.Timestamp) tableModel.getValueAt(row, 3);

        java.math.BigDecimal totalAmount =
                new java.math.BigDecimal(
                        tableModel.getValueAt(row, 4).toString());

        Booking booking = new Booking(
                bookingId,
                userId,
                showtimeId,
                bookingDate,
                totalAmount,
                status
        );

        if (bookingDao.updateBooking(booking)) {

            JOptionPane.showMessageDialog(this,
                    "Booking " + status.toLowerCase() + " successfully!");

            loadBookings();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Failed to update booking.");
        }
    }
}
