
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BookingApprovalGUI extends JFrame {

    private JTable bookingTable;
    private DefaultTableModel tableModel;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color background =
            new Color(245, 247, 251);

    public BookingApprovalGUI() {

        setTitle("CampusConnect - Booking Approval");

        setSize(1150, 650);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());

        main.setBackground(background);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
            BorderFactory.createEmptyBorder(
                20, 25, 20, 25
            )
        );

        JLabel title = new JLabel(
            "Venue Booking Approval"
        );

        title.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        title.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        // CONTENT
        JPanel content = new JPanel(new BorderLayout(15, 15));

        content.setBackground(background);

        content.setBorder(
            BorderFactory.createEmptyBorder(
                25, 25, 25, 25
            )
        );

        JLabel heading = new JLabel(
            "Manage Campus Venue Requests"
        );

        heading.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        heading.setForeground(darkBlue);

        // TABLE
        String[] columns = {
            "Booking ID",
            "Venue",
            "Event",
            "Organizer ID",
            "Date",
            "Start Time",
            "End Time",
            "Status"
        };

        tableModel = new DefaultTableModel(
            columns, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        bookingTable = new JTable(tableModel);

        bookingTable.setRowHeight(30);

        bookingTable.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        bookingTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        bookingTable.getTableHeader().setBackground(
            darkBlue
        );

        bookingTable.getTableHeader().setForeground(
            Color.WHITE
        );

        JScrollPane scrollPane =
            new JScrollPane(bookingTable);

        // BUTTONS
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 10)
        );

        buttons.setBackground(background);

        JButton approveButton =
            new JButton("Approve Booking");

        approveButton.setBackground(
            new Color(35, 145, 105)
        );

        approveButton.setForeground(Color.WHITE);

        JButton rejectButton =
            new JButton("Reject Booking");

        rejectButton.setBackground(
            new Color(190, 65, 65)
        );

        rejectButton.setForeground(Color.WHITE);

        JButton refreshButton =
            new JButton("Refresh");

        JButton closeButton =
            new JButton("Close");

        approveButton.addActionListener(e ->
            updateBookingStatus("APPROVED")
        );

        rejectButton.addActionListener(e ->
            updateBookingStatus("REJECTED")
        );

        refreshButton.addActionListener(e ->
            loadBookings()
        );

        closeButton.addActionListener(e ->
            dispose()
        );

        buttons.add(approveButton);
        buttons.add(rejectButton);
        buttons.add(refreshButton);
        buttons.add(closeButton);

        content.add(heading, BorderLayout.NORTH);

        content.add(scrollPane, BorderLayout.CENTER);

        content.add(buttons, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);

        main.add(content, BorderLayout.CENTER);

        add(main);

        loadBookings();
    }

    // LOAD ALL BOOKINGS
    private void loadBookings() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT id, venue_id, event_id, organizer_id, " +
            "booking_date, start_time, end_time, status " +
            "FROM venue_bookings ORDER BY id DESC";

        try (
            Connection connection = Database.connect();

            PreparedStatement statement =
                connection.prepareStatement(sql);

            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                int venueId =
                    result.getInt("venue_id");

                int eventId =
                    result.getInt("event_id");

                String venueName =
                    getVenueName(connection, venueId);

                String eventName =
                    getEventName(connection, eventId);

                Object[] row = {

                    result.getInt("id"),

                    venueName,

                    eventName,

                    result.getInt("organizer_id"),

                    result.getString("booking_date"),

                    result.getString("start_time"),

                    result.getString("end_time"),

                    result.getString("status")
                };

                tableModel.addRow(row);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load bookings: " +
                e.getMessage()
            );
        }
    }

    // GET VENUE NAME
    private String getVenueName(
            Connection connection, int venueId)
            throws SQLException {

        String sql =
            "SELECT name FROM venues WHERE id = ?";

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, venueId);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("name");
                }
            }
        }

        return "Unknown Venue";
    }

    // GET EVENT NAME
    private String getEventName(
            Connection connection, int eventId)
            throws SQLException {

        String sql =
            "SELECT title FROM events WHERE id = ?";

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, eventId);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("title");
                }
            }
        }

        return "Unknown Event";
    }

    // APPROVE OR REJECT BOOKING
    private void updateBookingStatus(String newStatus) {

        int selectedRow =
            bookingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a booking first."
            );

            return;
        }

        int bookingId = Integer.parseInt(
            tableModel.getValueAt(
                selectedRow, 0
            ).toString()
        );

        String currentStatus =
            tableModel.getValueAt(
                selectedRow, 7
            ).toString();

        if (!currentStatus.equals("PENDING")) {

            JOptionPane.showMessageDialog(
                this,
                "Only pending bookings can be updated."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to " +
            newStatus.toLowerCase() +
            " this booking?",
            "Confirm Action",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "UPDATE venue_bookings SET status = ? " +
            "WHERE id = ? AND status = 'PENDING'";

        try (
            Connection connection = Database.connect();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setString(1, newStatus);

            statement.setInt(2, bookingId);

            int updated =
                statement.executeUpdate();

            if (updated > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Booking " +
                    newStatus.toLowerCase() +
                    " successfully!"
                );

                loadBookings();

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Booking could not be updated. " +
                    "It may already have been processed."
                );

                loadBookings();
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
            );
        }
    }

    // MAIN METHOD FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new BookingApprovalGUI().setVisible(true);

        });
    }
}
