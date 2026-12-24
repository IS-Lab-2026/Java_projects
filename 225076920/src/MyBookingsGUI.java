
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyBookingsGUI extends JFrame {

    private final int organizerId;

    private JTable table;
    private DefaultTableModel model;

    public MyBookingsGUI(int organizerId) {

        this.organizerId = organizerId;

        VenueDatabase.initialize();

        setTitle("CampusConnect - My Venue Bookings");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));

        main.setBackground(new Color(245, 247, 251));

        main.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel heading = new JLabel("My Venue Bookings");

        heading.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        heading.setForeground(new Color(20, 43, 75));

        model = new DefaultTableModel(
            new String[]{
                "Booking ID",
                "Venue",
                "Event",
                "Date",
                "Start Time",
                "End Time",
                "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(35);

        JScrollPane scroll = new JScrollPane(table);

        JButton refreshButton = new JButton("Refresh Bookings");

        JButton closeButton = new JButton("Close");

        refreshButton.addActionListener(e -> loadBookings());

        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttons.setOpaque(false);

        buttons.add(refreshButton);
        buttons.add(closeButton);

        main.add(heading, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        loadBookings();
    }

    private void loadBookings() {

        model.setRowCount(0);

        List<VenueBooking> bookings =
            VenueDatabase.getBookingsByOrganizer(organizerId);

        for (VenueBooking booking : bookings) {

            model.addRow(new Object[]{
                booking.getId(),
                booking.getVenueName(),
                booking.getEventTitle(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getStatus()
            });
        }

        if (bookings.isEmpty()) {

            setTitle(
                "CampusConnect - My Venue Bookings (No bookings yet)"
            );
        } else {

            setTitle(
                "CampusConnect - My Venue Bookings (" +
                bookings.size() + " requests)"
            );
        }
    }
}
