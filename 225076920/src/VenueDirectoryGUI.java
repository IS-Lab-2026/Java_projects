
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VenueDirectoryGUI extends JFrame {

    private final int organizerId;

    private JTable venueTable;
    private DefaultTableModel model;

    public VenueDirectoryGUI(int organizerId) {

        this.organizerId = organizerId;

        VenueDatabase.initialize();

        setTitle("CampusConnect - Campus Venues");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(245, 247, 251));
        main.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel heading = new JLabel("Campus Venue Directory");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(20, 43, 75));

        JLabel subtitle = new JLabel(
            "Explore campus facilities and request a venue for your event."
        );

        subtitle.setForeground(Color.GRAY);

        JPanel top = new JPanel(new GridLayout(2, 1, 5, 5));
        top.setOpaque(false);
        top.add(heading);
        top.add(subtitle);

        // TABLE
        model = new DefaultTableModel(
            new String[]{
                "ID", "Venue Name", "Location",
                "Capacity", "Facilities", "Description"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        venueTable = new JTable(model);
        venueTable.setRowHeight(35);
        venueTable.setFont(new Font("Arial", Font.PLAIN, 13));
        venueTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        venueTable.getColumnModel().getColumn(0)
            .setPreferredWidth(40);

        venueTable.getColumnModel().getColumn(1)
            .setPreferredWidth(150);

        venueTable.getColumnModel().getColumn(5)
            .setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(venueTable);

        // BUTTONS
        JButton bookButton = new JButton("Request Venue Booking");
        bookButton.setBackground(new Color(38, 105, 190));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFocusPainted(false);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        bookButton.addActionListener(e -> requestBooking());

        refreshButton.addActionListener(e -> loadVenues());

        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);

        buttons.add(bookButton);
        buttons.add(refreshButton);
        buttons.add(closeButton);

        main.add(top, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        loadVenues();
    }

    // LOAD VENUES
    private void loadVenues() {

        model.setRowCount(0);

        List<Venue> venues = VenueDatabase.getAllVenues();

        for (Venue venue : venues) {

            model.addRow(new Object[]{
                venue.getId(),
                venue.getName(),
                venue.getLocation(),
                venue.getCapacity(),
                venue.getFacilities(),
                venue.getDescription()
            });
        }
    }

    // REQUEST BOOKING
    private void requestBooking() {

        int selectedRow = venueTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a campus venue first."
            );

            return;
        }

        int venueId = (int) model.getValueAt(
            selectedRow, 0
        );

        String venueName = (String) model.getValueAt(
            selectedRow, 1
        );

        // GET ORGANIZER EVENTS
        List<Event> events =
            Database.getEventsByOrganizer(organizerId);

        if (events.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "You must publish an event before requesting a venue."
            );

            return;
        }

        JComboBox<EventChoice> eventCombo =
            new JComboBox<>();

        for (Event event : events) {
            eventCombo.addItem(new EventChoice(event));
        }

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Selected Venue: " + venueName));

        panel.add(new JLabel("Select Your Published Event:"));

        panel.add(eventCombo);

        int choice = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Request Venue Booking",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        EventChoice selectedEvent =
            (EventChoice) eventCombo.getSelectedItem();

        if (selectedEvent == null) {
            return;
        }

        Event event = selectedEvent.event;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Venue: " + venueName +
            "\nEvent: " + event.getTitle() +
            "\nDate: " + event.getEventDate() +
            "\nTime: " + event.getStartTime() +
            " - " + event.getEndTime() +
            "\n\nSubmit this booking request?",
            "Confirm Booking",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = VenueDatabase.createBooking(
            venueId,
            event.getId(),
            organizerId,
            event.getEventDate(),
            event.getStartTime(),
            event.getEndTime()
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Your venue booking request was submitted successfully!\n" +
                "Status: PENDING APPROVAL"
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Booking could not be submitted.\n" +
                "This venue may already have a conflicting request.\n" +
                "Please check the date and time.",
                "Booking Failed",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // EVENT SELECTION ITEM
    private static class EventChoice {

        private final Event event;

        public EventChoice(Event event) {
            this.event = event;
        }

        @Override
        public String toString() {
            return event.getTitle() +
                " (" + event.getEventDate() + ")";
        }
    }
}
