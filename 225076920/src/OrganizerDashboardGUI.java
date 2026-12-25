
import javax.swing.*;
import java.awt.*;

public class OrganizerDashboardGUI extends JFrame {

    private final int organizerId;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color background =
            new Color(245, 247, 251);

    public OrganizerDashboardGUI(
            String organizerName,
            int organizerId) {

        this.organizerId = organizerId;

        setTitle("CampusConnect - Organizer Dashboard");
        setSize(1000, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(background);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
            BorderFactory.createEmptyBorder(
                20, 30, 20, 30
            )
        );

        JLabel title = new JLabel("Organizer Dashboard");

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel welcome =
            new JLabel("Welcome, " + organizerName);

        welcome.setFont(new Font("Arial", Font.PLAIN, 15));
        welcome.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        // CONTENT
        JPanel content = new JPanel();

        content.setBackground(background);

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBorder(
            BorderFactory.createEmptyBorder(
                35, 45, 35, 45
            )
        );

        JLabel heading =
            new JLabel("Manage Your Campus Activities");

        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(darkBlue);

        JLabel description = new JLabel(
            "Publish events, manage attendance and book campus venues."
        );

        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setForeground(Color.GRAY);

        // CREATE EVENT
        JButton createEventButton =
            createButton("Create New Event", new Color(38, 105, 190));

        createEventButton.addActionListener(e -> {

            new CreateEventGUI(organizerId).setVisible(true);
        });

        // ATTENDANCE
        JButton attendanceButton =
            createButton("Manage Attendance", new Color(35, 145, 105));

        attendanceButton.addActionListener(e -> {

            new OrganizerAttendanceGUI(organizerId)
                .setVisible(true);
        });

        // BROWSE VENUES
        JButton venuesButton =
            createButton("Browse Campus Venues", new Color(115, 80, 175));

        venuesButton.addActionListener(e -> {

            new VenueDirectoryGUI(organizerId)
                .setVisible(true);
        });

        // MY BOOKINGS
        JButton bookingsButton =
            createButton("My Venue Bookings", new Color(180, 120, 40));

        bookingsButton.addActionListener(e -> {

            new MyBookingsGUI(organizerId)
                .setVisible(true);
        });

        // LOGOUT
        JButton logoutButton =
            new JButton("Logout");

        logoutButton.setMaximumSize(
            new Dimension(180, 42)
        );

        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                dispose();

                new HomeGUI().setVisible(true);
            }
        });

        // ADD COMPONENTS
        content.add(heading);

        content.add(Box.createVerticalStrut(12));

        content.add(description);

        content.add(Box.createVerticalStrut(35));

        content.add(createEventButton);

        content.add(Box.createVerticalStrut(15));

        content.add(attendanceButton);

        content.add(Box.createVerticalStrut(15));

        content.add(venuesButton);

        content.add(Box.createVerticalStrut(15));

        content.add(bookingsButton);

        content.add(Box.createVerticalStrut(35));

        content.add(logoutButton);

        main.add(header, BorderLayout.NORTH);

        main.add(content, BorderLayout.CENTER);

        add(main);
    }

    // REUSABLE BUTTON DESIGN
    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
            new Dimension(300, 48)
        );

        return button;
    }
}
