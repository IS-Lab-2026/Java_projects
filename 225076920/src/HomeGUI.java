
import javax.swing.*;
import java.awt.*;

public class HomeGUI extends JFrame {

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color blue =
            new Color(38, 105, 190);

    private final Color background =
            new Color(245, 247, 251);

    public HomeGUI() {

        setTitle("CampusConnect - University Events");
        setSize(1050, 650);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());

        main.setBackground(background);

        // SIDEBAR
        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(230, 0));

        sidebar.setBackground(darkBlue);

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(
                25, 20, 25, 20
            )
        );

        JLabel logo = new JLabel("CampusConnect");

        logo.setForeground(Color.WHITE);

        logo.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        sidebar.add(logo);

        sidebar.add(Box.createVerticalStrut(55));

        JButton homeButton = createSidebarButton("Home");

        JButton browseButton =
            createSidebarButton("Browse Events");

        JButton venuesButton =
            createSidebarButton("Campus Venues");

        JButton aboutButton =
            createSidebarButton("About Us");

        JButton loginButton =
            createSidebarButton("Organizer Login");

        sidebar.add(homeButton);
        sidebar.add(Box.createVerticalStrut(20));

        sidebar.add(browseButton);
        sidebar.add(Box.createVerticalStrut(20));

        sidebar.add(venuesButton);
        sidebar.add(Box.createVerticalStrut(20));

        sidebar.add(aboutButton);

        sidebar.add(Box.createVerticalGlue());

        sidebar.add(loginButton);

        // CONTENT
        JPanel content = new JPanel(new BorderLayout());

        content.setBackground(background);

        content.setBorder(
            BorderFactory.createEmptyBorder(
                35, 30, 35, 30
            )
        );

        JLabel heading =
            new JLabel("University Campus Dashboard");

        heading.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        heading.setForeground(darkBlue);

        JLabel subtitle = new JLabel(
            "Discover what's happening around your campus."
        );

        subtitle.setForeground(Color.GRAY);

        JPanel top = new JPanel();

        top.setBackground(background);

        top.setLayout(
            new BoxLayout(top, BoxLayout.Y_AXIS)
        );

        top.add(heading);
        top.add(Box.createVerticalStrut(12));
        top.add(subtitle);

        // WELCOME PANEL
        JPanel welcome = new JPanel();

        welcome.setLayout(
            new BoxLayout(welcome, BoxLayout.Y_AXIS)
        );

        welcome.setBackground(blue);

        welcome.setBorder(
            BorderFactory.createEmptyBorder(
                30, 30, 30, 30
            )
        );

        JLabel welcomeTitle =
            new JLabel("Welcome to CampusConnect!");

        welcomeTitle.setForeground(Color.WHITE);

        welcomeTitle.setFont(
            new Font("Arial", Font.BOLD, 26)
        );

        JLabel welcomeText = new JLabel(
            "Your university events, all in one place."
        );

        welcomeText.setForeground(Color.WHITE);

        JButton exploreButton =
            new JButton("Explore Events");

        exploreButton.addActionListener(e ->
            openBrowseEvents()
        );

        welcome.add(welcomeTitle);

        welcome.add(Box.createVerticalStrut(12));

        welcome.add(welcomeText);

        welcome.add(Box.createVerticalStrut(20));

        welcome.add(exploreButton);

        // INFORMATION CARDS
        JPanel cards = new JPanel(
            new GridLayout(1, 3, 15, 15)
        );

        cards.setBackground(background);

        cards.add(createInfoCard(
            "Upcoming Events",
            "Discover campus activities"
        ));

        cards.add(createInfoCard(
            "Campus Venues",
            "Explore available places"
        ));

        cards.add(createInfoCard(
            "Attendance",
            "Register for events"
        ));

        JPanel center = new JPanel(
            new BorderLayout(20, 25)
        );

        center.setBackground(background);

        center.add(top, BorderLayout.NORTH);
        center.add(welcome, BorderLayout.CENTER);

        center.add(cards, BorderLayout.SOUTH);

        content.add(center, BorderLayout.CENTER);

        // NAVIGATION ACTIONS
        homeButton.addActionListener(e -> {
            setVisible(true);
        });

        browseButton.addActionListener(e ->
            openBrowseEvents()
        );

        venuesButton.addActionListener(e ->
            JOptionPane.showMessageDialog(
                this,
                "Campus venue management is coming in Stage 9."
            )
        );

        aboutButton.addActionListener(e ->
            JOptionPane.showMessageDialog(
                this,
                "CampusConnect helps university students "
                + "discover campus events and activities."
            )
        );

        loginButton.addActionListener(e -> {

            new LoginGUI().setVisible(true);
        });

        main.add(sidebar, BorderLayout.WEST);

        main.add(content, BorderLayout.CENTER);

        add(main);
    }

    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);

        button.setMaximumSize(
            new Dimension(190, 42)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setForeground(Color.WHITE);

        button.setBackground(darkBlue);

        button.setBorderPainted(false);

        button.setFocusPainted(false);

        return button;
    }

    private JPanel createInfoCard(
            String title,
            String description) {

        JPanel card = new JPanel();

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 228, 235)
                ),
                BorderFactory.createEmptyBorder(
                    18, 15, 18, 15
                )
            )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
            new Font("Arial", Font.BOLD, 17)
        );

        JLabel text = new JLabel(description);

        text.setForeground(Color.GRAY);

        card.add(heading);

        card.add(Box.createVerticalStrut(10));

        card.add(text);

        return card;
    }

    private void openBrowseEvents() {

        new BrowseEventsGUI().setVisible(true);
    }
}
