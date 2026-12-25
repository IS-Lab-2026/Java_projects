
import javax.swing.*;
import java.awt.*;

public class AdminDashboardGUI extends JFrame {

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color background =
            new Color(245, 247, 251);

    public AdminDashboardGUI(String adminName) {

        setTitle("CampusConnect - Administrator Dashboard");

        setSize(1100, 750);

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

        JLabel title = new JLabel(
            "Administrator Dashboard"
        );

        title.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        title.setForeground(Color.WHITE);

        JLabel welcome = new JLabel(
            "Welcome, " + adminName
        );

        welcome.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        welcome.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        header.add(welcome, BorderLayout.EAST);

        // SIDEBAR
        JPanel sidebar = new JPanel();

        sidebar.setBackground(darkBlue);

        sidebar.setPreferredSize(
            new Dimension(250, 600)
        );

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(
                25, 15, 25, 15
            )
        );

        JLabel logo = new JLabel("CampusConnect");

        logo.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        logo.setForeground(Color.WHITE);

        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);

        sidebar.add(Box.createVerticalStrut(50));

        addSidebarButton(sidebar, "Dashboard");

        addSidebarButton(sidebar, "Manage Events");

        addSidebarButton(sidebar, "Manage Venues");

        addSidebarButton(sidebar, "Booking Requests");

        addSidebarButton(sidebar, "Organizers");

        addSidebarButton(sidebar, "Announcements");

        // CONTENT
        JPanel content = new JPanel();

        content.setBackground(background);

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBorder(
            BorderFactory.createEmptyBorder(
                35, 35, 35, 35
            )
        );

        JLabel heading = new JLabel(
            "Campus Administration"
        );

        heading.setFont(
            new Font("Arial", Font.BOLD, 30)
        );

        heading.setForeground(darkBlue);

        JLabel description = new JLabel(
            "Manage university activities, events and campus facilities."
        );

        description.setForeground(Color.GRAY);

        description.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        content.add(heading);

        content.add(Box.createVerticalStrut(12));

        content.add(description);

        content.add(Box.createVerticalStrut(40));

        // DASHBOARD CARDS
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));

        cards.setBackground(background);

        cards.setMaximumSize(
            new Dimension(750, 330)
        );

        cards.add(createCard(
            "Manage Events",
            "View and manage published campus events."
        ));

        cards.add(createCard(
            "Manage Venues",
            "Add, update and remove campus venues."
        ));

        cards.add(createCard(
            "Booking Requests",
            "Approve or reject venue booking requests."
        ));

        cards.add(createCard(
            "Announcements",
            "Publish important campus information."
        ));

        content.add(cards);

        content.add(Box.createVerticalStrut(40));

        JButton logout = new JButton("Logout");

        logout.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        logout.setMaximumSize(
            new Dimension(160, 42)
        );

        logout.setAlignmentX(Component.LEFT_ALIGNMENT);

        logout.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                dispose();

                new AdminLoginGUI().setVisible(true);
            }
        });

        content.add(logout);

        main.add(header, BorderLayout.NORTH);

        main.add(sidebar, BorderLayout.WEST);

        main.add(content, BorderLayout.CENTER);

        add(main);
    }

    // SIDEBAR BUTTON
    private void addSidebarButton(
            JPanel sidebar,
            String text) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        button.setForeground(Color.WHITE);

        button.setBackground(darkBlue);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setMaximumSize(
            new Dimension(220, 48)
        );

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.addActionListener(e -> showComingSoon(text));

        sidebar.add(button);

        sidebar.add(Box.createVerticalStrut(10));
    }

    // DASHBOARD CARD
    private JPanel createCard(
            String title,
            String description) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 240)
                ),
                BorderFactory.createEmptyBorder(
                    20, 20, 20, 20
                )
            )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
            new Font("Arial", Font.BOLD, 19)
        );

        heading.setForeground(darkBlue);

        JLabel details = new JLabel(
            "<html>" + description + "</html>"
        );

        details.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        details.setForeground(Color.GRAY);

        card.add(heading);

        card.add(Box.createVerticalStrut(15));

        card.add(details);

        return card;
    }

    // TEMPORARY NAVIGATION
    private void showComingSoon(String feature) {

        JOptionPane.showMessageDialog(
            this,
            feature + " will be implemented in the next development stage.",
            "CampusConnect Administration",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}
