
package moviebookingsystem.view;import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private JButton moviesButton;
    private JButton hallsButton;
    private JButton seatsButton;
    private JButton showtimesButton;
    private JButton bookingsButton;
    private JButton paymentsButton;
    private JButton logoutButton;

    public AdminDashboard() {

        setTitle("Admin Dashboard");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(8, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 50, 25, 50));

        JLabel titleLabel = new JLabel("Administrator Dashboard");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        moviesButton = new JButton("Manage Movies");
        hallsButton = new JButton("Manage Cinema Halls");
        seatsButton = new JButton("Manage Seats");
        showtimesButton = new JButton("Manage Showtimes");
        bookingsButton = new JButton("View Bookings");
        paymentsButton = new JButton("View Payments");
        logoutButton = new JButton("Logout");

        panel.add(titleLabel);
        panel.add(moviesButton);
        panel.add(hallsButton);
        panel.add(seatsButton);
        panel.add(showtimesButton);
        panel.add(bookingsButton);
        panel.add(paymentsButton);
        panel.add(logoutButton);

        add(panel);
        moviesButton.addActionListener(e -> {
    new MovieFrame().setVisible(true);
});
        hallsButton.addActionListener(e -> {
    new CinemaHallFrame().setVisible(true);
});
        seatsButton.addActionListener(e -> {
    new SeatManagementFrame().setVisible(true);
});
        showtimesButton.addActionListener(e -> {
    new ShowtimeFrame().setVisible(true);
});
        bookingsButton.addActionListener(e -> {
    new BookingFrame().setVisible(true);
});
        paymentsButton.addActionListener(e -> {
    new PaymentFrame().setVisible(true);
});
        logoutButton.addActionListener(e -> {
    new LoginFrame().setVisible(true);
    dispose();
});
    }
}