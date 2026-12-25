
package moviebookingsystem.view;

import moviebookingsystem.model.User;
import moviebookingsystem.model.Seat;
import moviebookingsystem.model.ShowTime;
import moviebookingsystem.model.Booking;
import moviebookingsystem.model.BookingSeat;
import moviebookingsystem.model.Payment;

import moviebookingsystem.dao.SeatDao;
import moviebookingsystem.dao.ShowtimeDao;
import moviebookingsystem.dao.BookingDao;
import moviebookingsystem.dao.BookingSeatDao;
import moviebookingsystem.dao.PaymentDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.math.BigDecimal;

public class SeatSelectionFrame extends JFrame {

    private JTable showtimeTable;
    private JTable seatTable;

    private DefaultTableModel showtimeModel;
    private DefaultTableModel seatModel;

    private JButton selectButton;
    private JButton confirmButton;
    private JButton backButton;

    private User loggedInUser;

    private SeatDao seatDao = new SeatDao();
    private ShowtimeDao showtimeDao = new ShowtimeDao();
    private BookingDao bookingDao = new BookingDao();
    private BookingSeatDao bookingSeatDao = new BookingSeatDao();
    private PaymentDao paymentDao = new PaymentDao();

    private ShowTime selectedShowtime;
    private int selectedSeatId = -1;

    public SeatSelectionFrame(User user) {

        loggedInUser = user;

        setTitle("Movie Ticket Booking");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        showtimeModel = new DefaultTableModel(
            new String[]{
                "Showtime ID", "Movie ID", "Hall ID",
                "Date", "Time", "Ticket Price"
            }, 0
        );

        seatModel = new DefaultTableModel(
            new String[]{
                "Seat ID", "Hall ID", "Seat Number"
            }, 0
        );

        showtimeTable = new JTable(showtimeModel);
        seatTable = new JTable(seatModel);

        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel showtimePanel = new JPanel(new BorderLayout());

        showtimePanel.add(
            new JLabel("1. Select a Showtime"),
            BorderLayout.NORTH
        );

        showtimePanel.add(
            new JScrollPane(showtimeTable),
            BorderLayout.CENTER
        );

        JPanel seatPanel = new JPanel(new BorderLayout());

        seatPanel.add(
            new JLabel("2. Select an Available Seat"),
            BorderLayout.NORTH
        );

        seatPanel.add(
            new JScrollPane(seatTable),
            BorderLayout.CENTER
        );

        mainPanel.add(showtimePanel);
        mainPanel.add(seatPanel);

        selectButton = new JButton("Select Seat");
        confirmButton = new JButton("Confirm Booking and Pay");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(selectButton);
        buttonPanel.add(confirmButton);
        buttonPanel.add(backButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadShowtimes();

        showtimeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadAvailableSeats();
            }
        });

        selectButton.addActionListener(e -> selectSeat());

        confirmButton.addActionListener(e -> confirmBooking());

        backButton.addActionListener(e -> {
            new CustomerDashboard(loggedInUser).setVisible(true);
            dispose();
        });
    }

    // Load all showtimes
    private void loadShowtimes() {

        showtimeModel.setRowCount(0);

        List<ShowTime> showtimes = showtimeDao.getAllShowtimes();

        System.out.println("Showtimes loaded: " + showtimes.size());

        for (ShowTime showtime : showtimes) {

            showtimeModel.addRow(new Object[]{
                showtime.getShowtimeId(),
                showtime.getMovieId(),
                showtime.getHallId(),
                showtime.getShowDate(),
                showtime.getShowTime(),
                showtime.getTicketPrice()
            });
        }
    }

    // Load available seats
    private void loadAvailableSeats() {

        int row = showtimeTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        int showtimeId = Integer.parseInt(
            showtimeModel.getValueAt(row, 0).toString()
        );

        selectedShowtime = null;
        selectedSeatId = -1;

        seatModel.setRowCount(0);

        for (ShowTime showtime : showtimeDao.getAllShowtimes()) {

            if (showtime.getShowtimeId() == showtimeId) {
                selectedShowtime = showtime;
                break;
            }
        }

        if (selectedShowtime == null) {
            return;
        }

        List<Seat> seats = seatDao.getAllSeats();

        List<BookingSeat> bookedSeats =
            bookingSeatDao.getAllBookingSeats();

        for (Seat seat : seats) {

            if (seat.getHallId() != selectedShowtime.getHallId()) {
                continue;
            }

            boolean alreadyBooked = false;

            for (BookingSeat booked : bookedSeats) {

                if (booked.getShowtimeId() == showtimeId
                        && booked.getSeatId() == seat.getSeatId()) {

                    alreadyBooked = true;
                    break;
                }
            }

            if (!alreadyBooked) {

                seatModel.addRow(new Object[]{
                    seat.getSeatId(),
                    seat.getHallId(),
                    seat.getSeatNumber()
                });
            }
        }

        System.out.println("Available seats: " + seatModel.getRowCount());
    }

    // Select a seat
    private void selectSeat() {

        if (selectedShowtime == null) {

            JOptionPane.showMessageDialog(this,
                "Please select a showtime first.");

            return;
        }

        int row = seatTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                "Please select an available seat.");

            return;
        }

        selectedSeatId = Integer.parseInt(
            seatModel.getValueAt(row, 0).toString()
        );

        JOptionPane.showMessageDialog(this,
            "Seat selected successfully!");

        System.out.println("Selected seat ID: " + selectedSeatId);
    }

    // Confirm booking and save simulated payment
    private void confirmBooking() {

        System.out.println("CONFIRM BOOKING METHOD STARTED");

        if (selectedShowtime == null) {

            JOptionPane.showMessageDialog(this,
                "Please select a showtime first.");

            return;
        }

        if (selectedSeatId == -1) {

            JOptionPane.showMessageDialog(this,
                "Please select a seat first.");

            return;
        }

        BigDecimal amount = selectedShowtime.getTicketPrice();

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Ticket Price: " + amount
                + "\nDo you want to proceed with payment?",
            "Confirm Booking",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String[] methods = {
            "CASH", "MOBILE_MONEY", "CARD"
        };

        String method = (String) JOptionPane.showInputDialog(
            this,
            "Select payment method:",
            "Payment",
            JOptionPane.QUESTION_MESSAGE,
            null,
            methods,
            methods[0]
        );

        if (method == null) {
            return;
        }

       System.out.println("ABOUT TO CREATE BOOKING");

Booking booking;

try {
    System.out.println("Customer ID: " + loggedInUser.getUserId());
    System.out.println("Showtime ID: " + selectedShowtime.getShowtimeId());
    System.out.println("Amount: " + amount);

    booking = new Booking(
        0,
        loggedInUser.getUserId(),
        selectedShowtime.getShowtimeId(),
        null,
        amount,
        "PENDING"
    );

    System.out.println("BOOKING OBJECT CREATED");

} catch (Exception e) {
    System.out.println("ERROR WHILE CREATING BOOKING:");
    e.printStackTrace();
    return;
}

System.out.println("SAVING BOOKING...");

int bookingId = bookingDao.addBookingAndGetId(booking);

        System.out.println("Generated Booking ID: " + bookingId);

        if (bookingId == -1) {

            JOptionPane.showMessageDialog(this,
                "Booking could not be saved.");

            return;
        }

        // Save selected seat
        BookingSeat bookingSeat = new BookingSeat(
            bookingId,
            selectedSeatId,
            selectedShowtime.getShowtimeId()
        );

        System.out.println("SAVING SELECTED SEAT...");

        boolean seatSaved =
            bookingSeatDao.addBookingSeat(bookingSeat);

        if (!seatSaved) {

            System.out.println("SEAT SAVING FAILED");

            booking.setBookingId(bookingId);
            booking.setBookingStatus("CANCELLED");

            bookingDao.updateBooking(booking);

            JOptionPane.showMessageDialog(this,
                "Seat could not be reserved. Booking cancelled.");

            return;
        }

        System.out.println("SEAT SAVED SUCCESSFULLY");

        // Save simulated payment
        Payment payment = new Payment(
            0,
            bookingId,
            amount,
            method,
            "SUCCESS",
            null
        );

        System.out.println("SAVING PAYMENT...");

        boolean paymentSaved = paymentDao.addPayment(payment);

        if (!paymentSaved) {

            System.out.println("PAYMENT SAVING FAILED");

            bookingSeatDao.deleteBookingSeat(
                bookingId, selectedSeatId
            );

            booking.setBookingId(bookingId);
            booking.setBookingStatus("CANCELLED");

            bookingDao.updateBooking(booking);

            JOptionPane.showMessageDialog(this,
                "Payment could not be saved. Booking cancelled.");

            return;
        }

        System.out.println("PAYMENT SAVED SUCCESSFULLY");

        // Update booking status
        booking.setBookingId(bookingId);
        booking.setBookingStatus("CONFIRMED");

        System.out.println("UPDATING BOOKING STATUS...");

        boolean updated = bookingDao.updateBooking(booking);

        if (!updated) {

            JOptionPane.showMessageDialog(this,
                "Payment was saved, but booking status "
                + "could not be updated. Check the database.");

            return;
        }

        System.out.println("BOOKING CONFIRMED SUCCESSFULLY");

        // Display success message
        JOptionPane.showMessageDialog(this,
            "BOOKING SUCCESSFUL!"
            + "\nBooking ID: " + bookingId
            + "\nAmount Paid: " + amount
            + "\nPayment Method: " + method
        );

        selectedSeatId = -1;

        loadAvailableSeats();
    }
}
