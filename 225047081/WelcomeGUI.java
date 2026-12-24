
package gui_is;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class WelcomeGUI extends JFrame {

    private final Color BLUE = new Color(35, 75, 120);
    private final Color DARK_BLUE = new Color(20, 48, 80);
    private final Color LIGHT_BLUE = new Color(235, 243, 252);
    private final Color GREEN = new Color(39, 145, 85);

    public WelcomeGUI() {

        setTitle("Welcome - Smart Student Attendance Management System");

        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initializeGUI();
    }

    private void initializeGUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(Color.WHITE);

        // ================= HEADER =================

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(DARK_BLUE);

        header.setBorder(
                new EmptyBorder(15, 25, 15, 25));

        JLabel logo = new JLabel("🎓  SMART ATTENDANCE");

        logo.setFont(
                new Font("Arial", Font.BOLD, 20));

        logo.setForeground(Color.WHITE);

        JLabel systemLabel = new JLabel(
                "STUDENT MANAGEMENT SYSTEM");

        systemLabel.setFont(
                new Font("Arial", Font.BOLD, 12));

        systemLabel.setForeground(
                new Color(210, 225, 245));

        JPanel logoPanel = new JPanel(
                new GridLayout(2, 1, 0, 3));

        logoPanel.setOpaque(false);

        logoPanel.add(logo);
        logoPanel.add(systemLabel);

        header.add(logoPanel, BorderLayout.WEST);

        mainPanel.add(header, BorderLayout.NORTH);

        // ================= CENTER CONTENT =================

        JPanel center = new JPanel(
                new GridLayout(1, 2, 20, 0));

        center.setBackground(Color.WHITE);

        center.setBorder(
                new EmptyBorder(35, 35, 35, 35));

        // LEFT PANEL

        JPanel welcomePanel = new JPanel();

        welcomePanel.setLayout(
                new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));

        welcomePanel.setBackground(BLUE);

        welcomePanel.setBorder(
                new EmptyBorder(40, 30, 40, 30));

        JLabel welcomeLabel = new JLabel("WELCOME!");

        welcomeLabel.setFont(
                new Font("Arial", Font.BOLD, 34));

        welcomeLabel.setForeground(Color.WHITE);

        JLabel title = new JLabel(
                "<html>SMART STUDENT<br>" +
                "ATTENDANCE MANAGEMENT<br>" +
                "SYSTEM</html>");

        title.setFont(
                new Font("Arial", Font.BOLD, 23));

        title.setForeground(Color.WHITE);

        JLabel description = new JLabel(
                "<html>Manage student registration and attendance<br>" +
                "efficiently through one reliable platform.</html>");

        description.setFont(
                new Font("Arial", Font.PLAIN, 14));

        description.setForeground(
                new Color(225, 235, 250));

        welcomePanel.add(welcomeLabel);

        welcomePanel.add(Box.createVerticalStrut(25));

        welcomePanel.add(title);

        welcomePanel.add(Box.createVerticalStrut(20));

        welcomePanel.add(description);

        welcomePanel.add(Box.createVerticalGlue());

        JLabel slogan = new JLabel(
                "SMART MANAGEMENT. BETTER ATTENDANCE.");

        slogan.setFont(
                new Font("Arial", Font.BOLD, 11));

        slogan.setForeground(
                new Color(210, 225, 245));

        welcomePanel.add(slogan);

        // RIGHT PANEL

        JPanel informationPanel = new JPanel();

        informationPanel.setLayout(
                new BoxLayout(informationPanel, BoxLayout.Y_AXIS));

        informationPanel.setBackground(LIGHT_BLUE);

        informationPanel.setBorder(
                new EmptyBorder(35, 25, 35, 25));

        JLabel heading = new JLabel("Manage With Confidence");

        heading.setFont(
                new Font("Arial", Font.BOLD, 22));

        heading.setForeground(DARK_BLUE);

        JLabel intro = new JLabel(
                "<html>Everything you need to manage student<br>" +
                "attendance in one place.</html>");

        intro.setFont(
                new Font("Arial", Font.PLAIN, 13));

        intro.setForeground(new Color(75, 90, 110));

        informationPanel.add(heading);

        informationPanel.add(Box.createVerticalStrut(12));

        informationPanel.add(intro);

        informationPanel.add(Box.createVerticalStrut(30));

        addFeature(
                informationPanel,
                "01",
                "Student Registration",
                "Register and manage student information.");

        addFeature(
                informationPanel,
                "02",
                "Attendance Monitoring",
                "Record Present, Absent and Late.");

        addFeature(
                informationPanel,
                "03",
                "Attendance History",
                "Review students' attendance records.");

        informationPanel.add(Box.createVerticalGlue());

        JButton getStartedButton = new JButton("GET STARTED  →");

        styleButton(getStartedButton, GREEN);

        getStartedButton.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        getStartedButton.setMaximumSize(
                new Dimension(220, 48));

        informationPanel.add(getStartedButton);

        getStartedButton.addActionListener(e -> {

            new LoginGUI().setVisible(true);

            dispose();
        });

        center.add(welcomePanel);
        center.add(informationPanel);

        mainPanel.add(center, BorderLayout.CENTER);

        // ================= FOOTER =================

        JPanel footer = new JPanel(
                new BorderLayout());

        footer.setBackground(DARK_BLUE);

        footer.setBorder(
                new EmptyBorder(12, 20, 12, 20));

        JLabel footerText = new JLabel(
                "Smart Student Attendance Management System");

        footerText.setForeground(Color.WHITE);

        footerText.setFont(
                new Font("Arial", Font.PLAIN, 12));

        JLabel version = new JLabel("Version 1.0");

        version.setForeground(
                new Color(210, 225, 245));

        version.setFont(
                new Font("Arial", Font.PLAIN, 12));

        footer.add(footerText, BorderLayout.WEST);

        footer.add(version, BorderLayout.EAST);

        mainPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // ================= FEATURES =================

    private void addFeature(
            JPanel panel,
            String number,
            String heading,
            String description) {

        JPanel feature = new JPanel(
                new BorderLayout(12, 5));

        feature.setOpaque(false);

        feature.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel numberLabel = new JLabel(number);

        numberLabel.setFont(
                new Font("Arial", Font.BOLD, 18));

        numberLabel.setForeground(GREEN);

        JPanel textPanel = new JPanel(
                new GridLayout(2, 1, 0, 4));

        textPanel.setOpaque(false);

        JLabel title = new JLabel(heading);

        title.setFont(
                new Font("Arial", Font.BOLD, 14));

        title.setForeground(DARK_BLUE);

        JLabel detail = new JLabel(description);

        detail.setFont(
                new Font("Arial", Font.PLAIN, 11));

        detail.setForeground(
                new Color(85, 100, 120));

        textPanel.add(title);
        textPanel.add(detail);

        feature.add(numberLabel, BorderLayout.WEST);

        feature.add(textPanel, BorderLayout.CENTER);

        panel.add(feature);

        panel.add(Box.createVerticalStrut(22));
    }

    // ================= BUTTON STYLE =================

    private void styleButton(
            JButton button, Color color) {

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13));

        button.setOpaque(true);

        button.setContentAreaFilled(true);

        button.setBorderPainted(false);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 20, 12, 20));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());

            } catch (Exception ignored) {
            }

            new WelcomeGUI().setVisible(true);
        });
    }
}
