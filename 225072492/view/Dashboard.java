
package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class Dashboard extends JFrame {

    public static final String PAGE_HOME = "HOME";
    public static final String PAGE_REPORT = "REPORT";
    public static final String PAGE_LIST = "LIST";

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private final JButton navHomeBtn;
    private final JButton navReportBtn;
    private final JButton navListBtn;

    private final Home homePanel;
    private final Reportform reportFormPanel;
    private final ReportList reportListPanel;

    public Dashboard() {

        setTitle("WaterWatch - Community Water Monitoring System");
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        getContentPane().setBackground(new Color(240, 240, 240));

        // TOP HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(240, 240, 240));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("WaterWatch");
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 23));
        titleLabel.setForeground(Color.BLACK);

        JLabel subtitleLabel = new JLabel(
                "Community Water Problem Reporting and Monitoring System"
        );
        subtitleLabel.setFont(new Font("Tahoma", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.DARK_GRAY);

        JPanel titleArea = new JPanel();
        titleArea.setLayout(new BoxLayout(titleArea, BoxLayout.Y_AXIS));
        titleArea.setBackground(new Color(240, 240, 240));

        titleArea.add(titleLabel);
        titleArea.add(Box.createVerticalStrut(5));
        titleArea.add(subtitleLabel);

        header.add(titleArea, BorderLayout.WEST);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, Color.LIGHT_GRAY
                ),
                new EmptyBorder(15, 20, 15, 20)
        ));

        add(header, BorderLayout.NORTH);

        // LEFT NAVIGATION PANEL
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(245, 245, 245));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(20, 12, 20, 12));

        JLabel menuLabel = new JLabel("MAIN MENU");
        menuLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        menuLabel.setForeground(Color.DARK_GRAY);
        menuLabel.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(20));

        navHomeBtn = createNavButton("Home Dashboard");
        navReportBtn = createNavButton("Report a Problem");
        navListBtn = createNavButton("View & Track Reports");

        sidebar.add(navHomeBtn);
        sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(navReportBtn);
        sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(navListBtn);
        sidebar.add(Box.createVerticalGlue());

        JLabel versionLabel = new JLabel("WaterWatch Desktop v1.0");
        versionLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        versionLabel.setForeground(Color.GRAY);
        versionLabel.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(versionLabel);

        add(sidebar, BorderLayout.WEST);

        // CENTER CONTENT AREA
        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        homePanel = new Home();
        reportFormPanel = new Reportform();
        reportListPanel = new ReportList();

        contentPanel.add(homePanel, PAGE_HOME);
        contentPanel.add(reportFormPanel, PAGE_REPORT);
        contentPanel.add(reportListPanel, PAGE_LIST);

        add(contentPanel, BorderLayout.CENTER);

        showPage(PAGE_HOME);
    }

    // CREATE NORMAL WINDOWS-STYLE BUTTONS
    private JButton createNavButton(String text) {

        JButton btn = new JButton(text);

        btn.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(195, 38));
        btn.setPreferredSize(new Dimension(195, 38));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setFocusPainted(true);

        return btn;
    }

    // NAVIGATION BETWEEN INTERFACES
    public void showPage(String pageName) {
        cardLayout.show(contentPanel, pageName);
    }

    // GETTERS USED BY CONTROLLER

    public JButton getNavHomeBtn() {
        return navHomeBtn;
    }

    public JButton getNavReportBtn() {
        return navReportBtn;
    }

    public JButton getNavListBtn() {
        return navListBtn;
    }

    public Home getHomePanel() {
        return homePanel;
    }

    public Reportform getReportFormPanel() {
        return reportFormPanel;
    }

    public ReportList getReportsListPanel() {
        return reportListPanel;
    }
}

