
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class BrowseEventsGUI extends JFrame {

    private JPanel eventsPanel;
    private JTextField searchField;
    private JComboBox<String> categoryBox;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color blue =
            new Color(38, 105, 190);

    public BrowseEventsGUI() {

        setTitle("CampusConnect - Browse Events");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(245, 247, 251));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(darkBlue);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel title = new JLabel("Discover Campus Events");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        header.add(title, BorderLayout.WEST);

        // SEARCH AND FILTER
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 15));
        filters.setBackground(Color.WHITE);

        searchField = new JTextField(25);

        categoryBox = new JComboBox<>(new String[] {
            "All Categories",
            "Academic",
            "Technology",
            "Business",
            "Sports",
            "Social",
            "Entertainment",
            "Workshop",
            "Conference",
            "Other"
        });

        JButton searchButton = new JButton("Search");
        searchButton.setBackground(blue);
        searchButton.setForeground(Color.WHITE);

        JButton refreshButton = new JButton("Refresh");

        filters.add(new JLabel("Search:"));
        filters.add(searchField);
        filters.add(categoryBox);
        filters.add(searchButton);
        filters.add(refreshButton);

        // EVENT CARDS
        eventsPanel = new JPanel();
        eventsPanel.setLayout(
            new BoxLayout(eventsPanel, BoxLayout.Y_AXIS)
        );
        eventsPanel.setBackground(new Color(245, 247, 251));
        eventsPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        );

        JScrollPane scroll = new JScrollPane(eventsPanel);
        scroll.setBorder(null);

        searchButton.addActionListener(e -> loadEvents());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            categoryBox.setSelectedIndex(0);
            loadEvents();
        });

        categoryBox.addActionListener(e -> loadEvents());

        searchField.addActionListener(e -> loadEvents());

        main.add(header, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout());
        top.add(filters, BorderLayout.NORTH);
        top.add(scroll, BorderLayout.CENTER);

        main.add(top, BorderLayout.CENTER);

        add(main);

        loadEvents();
    }

    private void loadEvents() {

        eventsPanel.removeAll();

        List<Event> events = Database.getAllEvents();

        String search =
            searchField.getText().trim().toLowerCase();

        String category =
            (String) categoryBox.getSelectedItem();

        int displayed = 0;

        for (Event event : events) {

            boolean matchesSearch =
                event.getTitle().toLowerCase().contains(search)
                || event.getDescription().toLowerCase().contains(search)
                || event.getVenue().toLowerCase().contains(search);

            boolean matchesCategory =
                category.equals("All Categories")
                || event.getCategory().equalsIgnoreCase(category);

            if (matchesSearch && matchesCategory) {

                eventsPanel.add(createEventCard(event));

                eventsPanel.add(
                    Box.createVerticalStrut(15)
                );

                displayed++;
            }
        }

        if (displayed == 0) {

            JLabel empty = new JLabel(
                "No events found. Please check again later."
            );

            empty.setFont(new Font("Arial", Font.PLAIN, 18));

            empty.setBorder(
                BorderFactory.createEmptyBorder(40, 20, 40, 20)
            );

            eventsPanel.add(empty);
        }

        eventsPanel.revalidate();
        eventsPanel.repaint();
    }

    private JPanel createEventCard(Event event) {

        JPanel card = new JPanel(new BorderLayout(18, 10));

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)
            )
        );

        card.setMaximumSize(new Dimension(
            Integer.MAX_VALUE, 190
        ));

        // EVENT IMAGE
        JLabel imageLabel = new JLabel("Campus Event");
        imageLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        imageLabel.setPreferredSize(new Dimension(180, 145));
        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(225, 233, 245));

        if (event.getImagePath() != null
                && !event.getImagePath().isEmpty()) {

            ImageIcon original =
                new ImageIcon(event.getImagePath());

            if (original.getIconWidth() > 0) {

                Image scaled = original.getImage().getScaledInstance(
                    180, 145, Image.SCALE_SMOOTH
                );

                imageLabel.setIcon(new ImageIcon(scaled));
                imageLabel.setText("");
            }
        }

        // EVENT INFORMATION
        JPanel info = new JPanel();
        info.setBackground(Color.WHITE);

        info.setLayout(
            new BoxLayout(info, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel(event.getTitle());

        title.setFont(
            new Font("Arial", Font.BOLD, 21)
        );

        title.setForeground(new Color(20, 43, 75));

        JLabel category = new JLabel(
            "Category: " + event.getCategory()
        );

        JLabel date = new JLabel(
            "Date: " + event.getEventDate()
        );

        JLabel time = new JLabel(
            "Time: " + event.getStartTime()
            + " - " + event.getEndTime()
        );

        JLabel venue = new JLabel(
            "Venue: " + event.getVenue()
        );

        JLabel description = new JLabel(
            "<html>" + event.getDescription()
            + "</html>"
        );

        description.setForeground(Color.GRAY);

        info.add(title);
        info.add(Box.createVerticalStrut(8));
        info.add(category);
        info.add(date);
        info.add(time);
        info.add(venue);
        info.add(Box.createVerticalStrut(6));
        info.add(description);

        // DETAILS BUTTON
        JButton detailsButton = new JButton("View Details");

        detailsButton.setBackground(
            new Color(38, 105, 190)
        );

        detailsButton.setForeground(Color.WHITE);

        detailsButton.addActionListener(e -> {

            new EventDetailsGUI(event.getId())
                .setVisible(true);
        });

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(detailsButton);

        card.add(imageLabel, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.EAST);

        return card;
    }
}
