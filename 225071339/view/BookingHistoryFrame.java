
package moviebookingsystem.view;

import moviebookingsystem.model.User;
import moviebookingsystem.model.Booking;
import moviebookingsystem.dao.BookingDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookingHistoryFrame extends JFrame {

    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton backButton;

    private User loggedInUser;
    private BookingDao bookingDao = new BookingDao();

    public BookingHistoryFrame(User user) {

        loggedInUser = user;

        setTitle("My Booking History");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(
            new String[]{
                "Booking ID",
                "Showtime ID",
                "Booking Date",
                "Total Amount",
                "Status"
            }, 0
        );

        historyTable = new JTable(tableModel);

        JScrollPane scrollPane =
            new JScrollPane(historyTable);

        refreshButton = new JButton("Refresh History");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadBookingHistory());

        backButton.addActionListener(e -> {
            new CustomerDashboard(loggedInUser).setVisible(true);
            dispose();
        });

        loadBookingHistory();
    }

    private void loadBookingHistory() {

        tableModel.setRowCount(0);

        List<Booking> bookings =
            bookingDao.getBookingsByUserId(loggedInUser.getUserId());

        for (Booking booking : bookings) {

            tableModel.addRow(new Object[]{
                booking.getBookingId(),
                booking.getShowtimeId(),
                booking.getBookingDate(),
                booking.getTotalAmount(),
                booking.getBookingStatus()
            });
        }

        System.out.println("Bookings found: " + bookings.size());
    }
}
