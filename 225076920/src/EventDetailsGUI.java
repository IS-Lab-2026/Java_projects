
import javax.swing.*;
import java.awt.*;

public class EventDetailsGUI extends JFrame {

    private final int eventId;

    private final Color darkBlue =
            new Color(20, 43, 75);

    public EventDetailsGUI(int eventId) {

        this.eventId = eventId;

        Event event = Database.getEventById(eventId);

        setTitle("CampusConnect - Event Details");
        setSize(750, 650);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        if (event == null) {

            JOptionPane.showMessageDialog(
                this,
                "Event could not be found."
            );

            dispose();
            return;
        }

        JPanel main = new JPanel(new BorderLayout(15, 15));

        main.setBackground(Color.WHITE);

        main.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // EVENT TITLE
        JLabel title = new JLabel(event.getTitle());

        title.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        title.setForeground(darkBlue);

        // EVENT IMAGE
        JLabel imageLabel = new JLabel(
            "No event image available",
            SwingConstants.CENTER
        );

        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(230, 235, 245));
        imageLabel.setPreferredSize(new Dimension(350, 190));

        if (event.getImagePath() != null
                && !event.getImagePath().isEmpty()) {

            ImageIcon original =
                new ImageIcon(event.getImagePath());

            if (original.getIconWidth() > 0) {

                Image scaled =
                    original.getImage().getScaledInstance(
                        350, 190, Image.SCALE_SMOOTH
                    );

                imageLabel.setIcon(new ImageIcon(scaled));
                imageLabel.setText("");
            }
        }

        // EVENT INFORMATION
        JTextArea details = new JTextArea();

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);

        details.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        details.setText(
            "Category: " + event.getCategory()
            + "\n\nDate: " + event.getEventDate()
            + "\n\nStart Time: " + event.getStartTime()
            + "\n\nEnd Time: " + event.getEndTime()
            + "\n\nVenue: " + event.getVenue()
            + "\n\nDescription:\n"
            + event.getDescription()
            + "\n\nStudents attending: "
            + Database.getAttendanceCount(eventId)
        );

        details.setCaretPosition(0);

        JScrollPane detailsScroll =
            new JScrollPane(details);

        detailsScroll.setBorder(null);

        // ATTENDANCE BUTTON
        JButton attendButton =
            new JButton("I Will Attend");

        attendButton.setBackground(
            new Color(38, 105, 190)
        );

        attendButton.setForeground(Color.WHITE);

        attendButton.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        attendButton.addActionListener(
            e -> registerAttendance()
        );

        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(
            e -> dispose()
        );

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttons.setBackground(Color.WHITE);

        buttons.add(closeButton);
        buttons.add(attendButton);

        JPanel center = new JPanel(new BorderLayout(15, 15));

        center.setBackground(Color.WHITE);

        center.add(imageLabel, BorderLayout.NORTH);
        center.add(detailsScroll, BorderLayout.CENTER);

        main.add(title, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);
    }

    // STUDENT ATTENDANCE REGISTRATION
    private void registerAttendance() {

        JTextField nameField = new JTextField(20);

        JTextField emailField = new JTextField(20);

        JPanel panel = new JPanel(
            new GridLayout(0, 1, 5, 5)
        );

        panel.add(new JLabel("Your Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Your Student Email:"));
        panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Register for this Event",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();

        String email =
            emailField.getText().trim().toLowerCase();

        if (name.isEmpty() || email.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter your name and email."
            );

            return;
        }

        if (!email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid email address."
            );

            return;
        }

        boolean success = Database.registerAttendance(
            eventId,
            name,
            email
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Your attendance has been registered successfully!"
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Registration failed. You may already be registered "
                + "for this event, or a database error occurred."
            );
        }
    }
}
