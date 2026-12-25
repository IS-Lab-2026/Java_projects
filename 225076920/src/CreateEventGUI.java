
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class CreateEventGUI extends JFrame {

    private final int organizerId;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryBox;
    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField venueField;
    private JTextField imageField;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color blue =
            new Color(38, 105, 190);

    public CreateEventGUI(int organizerId) {

        this.organizerId = organizerId;

        setTitle("CampusConnect - Create Event");

        setSize(750, 750);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
        );

        JPanel main = new JPanel(new BorderLayout(15, 15));

        main.setBackground(Color.WHITE);

        main.setBorder(
            BorderFactory.createEmptyBorder(
                25, 35, 25, 35
            )
        );

        // Heading
        JLabel heading =
            new JLabel("Publish a Campus Event");

        heading.setFont(
            new Font("Arial", Font.BOLD, 26)
        );

        heading.setForeground(darkBlue);

        // Form
        JPanel form = new JPanel(
            new GridBagLayout()
        );

        form.setBackground(Color.WHITE);

        GridBagConstraints gbc =
            new GridBagConstraints();

        gbc.insets = new Insets(9, 6, 9, 6);

        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.weightx = 1;

        // Event title
        titleField = new JTextField(25);

        // Description
        descriptionArea = new JTextArea(5, 25);

        descriptionArea.setLineWrap(true);

        descriptionArea.setWrapStyleWord(true);

        JScrollPane descriptionScroll =
            new JScrollPane(descriptionArea);

        // Category
        categoryBox = new JComboBox<>(
            new String[] {
                "Academic",
                "Technology",
                "Business",
                "Sports",
                "Social",
                "Entertainment",
                "Workshop",
                "Conference",
                "Other"
            }
        );

        // Date and time
        dateField = new JTextField();

        dateField.setToolTipText(
            "Example: 2026-12-20"
        );

        startTimeField = new JTextField();

        startTimeField.setToolTipText(
            "Example: 09:00"
        );

        endTimeField = new JTextField();

        endTimeField.setToolTipText(
            "Example: 11:00"
        );

        // Venue
        venueField = new JTextField();

        // Image
        imageField = new JTextField();

        imageField.setEditable(false);

        JButton chooseImageButton =
            new JButton("Choose Image");

        chooseImageButton.addActionListener(
            e -> chooseImage()
        );

        JPanel imagePanel =
            new JPanel(new BorderLayout(5, 0));

        imagePanel.setBackground(Color.WHITE);

        imagePanel.add(
            imageField,
            BorderLayout.CENTER
        );

        imagePanel.add(
            chooseImageButton,
            BorderLayout.EAST
        );

        // Add form fields
        addRow(form, gbc, 0,
            "Event Title:", titleField);

        addRow(form, gbc, 1,
            "Description:", descriptionScroll);

        addRow(form, gbc, 2,
            "Category:", categoryBox);

        addRow(form, gbc, 3,
            "Event Date (YYYY-MM-DD):", dateField);

        addRow(form, gbc, 4,
            "Start Time (HH:MM):", startTimeField);

        addRow(form, gbc, 5,
            "End Time (HH:MM):", endTimeField);

        addRow(form, gbc, 6,
            "Campus Venue:", venueField);

        addRow(form, gbc, 7,
            "Event Image:", imagePanel);

        // Buttons
        JButton publishButton =
            new JButton("Publish Event");

        publishButton.setBackground(blue);

        publishButton.setForeground(Color.WHITE);

        publishButton.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        JButton cancelButton =
            new JButton("Cancel");

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttons.setBackground(Color.WHITE);

        buttons.add(cancelButton);

        buttons.add(publishButton);

        publishButton.addActionListener(
            e -> publishEvent()
        );

        cancelButton.addActionListener(
            e -> dispose()
        );

        main.add(heading, BorderLayout.NORTH);

        main.add(
            new JScrollPane(form),
            BorderLayout.CENTER
        );

        main.add(buttons, BorderLayout.SOUTH);

        add(main);
    }

    // Add form labels and fields
    private void addRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            Component component) {

        gbc.gridx = 0;

        gbc.gridy = row;

        gbc.weightx = 0.35;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;

        gbc.weightx = 0.65;

        panel.add(component, gbc);
    }

    // Choose event image
    private void chooseImage() {

        JFileChooser chooser =
            new JFileChooser();

        chooser.setDialogTitle(
            "Select Event Image"
        );

        int result =
            chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File selectedFile =
                chooser.getSelectedFile();

            String fileName =
                selectedFile.getName().toLowerCase();

            if (!(fileName.endsWith(".jpg")
                    || fileName.endsWith(".jpeg")
                    || fileName.endsWith(".png"))) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please select a JPG, JPEG or PNG image."
                );

                return;
            }

            imageField.setText(
                selectedFile.getAbsolutePath()
            );
        }
    }

    // Publish event
    private void publishEvent() {

        String title =
            titleField.getText().trim();

        String description =
            descriptionArea.getText().trim();

        String category =
            (String) categoryBox.getSelectedItem();

        String date =
            dateField.getText().trim();

        String start =
            startTimeField.getText().trim();

        String end =
            endTimeField.getText().trim();

        String venue =
            venueField.getText().trim();

        String image =
            imageField.getText().trim();

        // Validate empty fields
        if (title.isEmpty()
                || description.isEmpty()
                || date.isEmpty()
                || start.isEmpty()
                || end.isEmpty()
                || venue.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill in all required fields."
            );

            return;
        }

        // Validate date and time
        try {

            LocalDate eventDate =
                LocalDate.parse(date);

            LocalTime startTime =
                LocalTime.parse(start);

            LocalTime endTime =
                LocalTime.parse(end);

            if (eventDate.isBefore(LocalDate.now())) {

                JOptionPane.showMessageDialog(
                    this,
                    "Event date cannot be in the past."
                );

                return;
            }

            if (!endTime.isAfter(startTime)) {

                JOptionPane.showMessageDialog(
                    this,
                    "End time must be after start time."
                );

                return;
            }

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                this,
                "Invalid date or time.\n"
                + "Use YYYY-MM-DD and HH:MM."
            );

            return;
        }

        // Save event in database
        boolean success = Database.createEvent(
            organizerId,
            title,
            description,
            category,
            date,
            start,
            end,
            venue,
            image.isEmpty() ? null : image
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Your event has been published successfully!"
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Could not publish the event. Please try again."
            );
        }
    }
}
