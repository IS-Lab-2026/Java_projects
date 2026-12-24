package moviebookingsystem.view;


import moviebookingsystem.model.User;
import javax.swing.*;
import java.awt.*;

public class CustomerDashboard extends JFrame {

    private JButton moviesButton;
    private JButton showtimesButton;
    private JButton bookingButton;
    private JButton historyButton;
    private JButton logoutButton;
private User loggedInUser;
    public CustomerDashboard(User user) {
this.loggedInUser = user;
        setTitle("Customer Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel titleLabel = new JLabel("Welcome to Movie Ticket Booking");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        moviesButton = new JButton("Browse Movies");
        showtimesButton = new JButton("View Showtimes");
        bookingButton = new JButton("Book Tickets");
        historyButton = new JButton("Booking History");
        logoutButton = new JButton("Logout");

        panel.add(titleLabel);
        panel.add(moviesButton);
        panel.add(showtimesButton);
        panel.add(bookingButton);
        panel.add(historyButton);
        panel.add(logoutButton);

        add(panel);
        moviesButton.addActionListener(e -> {
    new MovieFrame().setVisible(true);
});
         showtimesButton.addActionListener(e -> {
    new SeatSelectionFrame(loggedInUser).setVisible(true);
    dispose();
});
              bookingButton.addActionListener(e -> {
    new SeatSelectionFrame(loggedInUser).setVisible(true);
});
              historyButton.addActionListener(e -> {
    new BookingHistoryFrame(loggedInUser).setVisible(true);
    dispose();
});
                logoutButton.addActionListener(e -> {
    new LoginFrame().setVisible(true);
    dispose();
});
    }
}