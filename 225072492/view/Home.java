
package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Home extends JPanel {

    private final JLabel lblTotalCount;
    private final JLabel lblPendingCount;
    private final JLabel lblInProgressCount;
    private final JLabel lblResolvedCount;

    private final JButton btnQuickReport;
    private final JButton btnQuickView;

    public Home() {

        setLayout(new BorderLayout(15, 20));
        setBackground(new Color(240, 240, 240));

        setBorder(new EmptyBorder(25, 25, 25, 25));

        // WELCOME SECTION
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(
                welcomePanel, BoxLayout.Y_AXIS
        ));

        welcomePanel.setBackground(new Color(240, 240, 240));
        welcomePanel.setBorder(new EmptyBorder(10, 5, 15, 5));

        JLabel title = new JLabel("Welcome to WaterWatch");

        title.setFont(new Font("Tahoma", Font.BOLD, 23));
        title.setForeground(Color.BLACK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Community Water Problem Reporting and Monitoring System"
        );

        subtitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
        subtitle.setForeground(Color.DARK_GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "<html>Report water shortages, leaking pipes and broken "
                + "water infrastructure.<br>"
                + "You can also view and monitor the progress of submitted reports.</html>"
        );

        description.setFont(new Font("Tahoma", Font.PLAIN, 12));
        description.setForeground(Color.DARK_GRAY);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomePanel.add(title);
        welcomePanel.add(Box.createVerticalStrut(8));
        welcomePanel.add(subtitle);
        welcomePanel.add(Box.createVerticalStrut(15));
        welcomePanel.add(description);
        welcomePanel.add(Box.createVerticalStrut(20));

        // QUICK ACTION BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnQuickReport = new JButton("Report a Water Problem");
        btnQuickView = new JButton("View and Track Reports");

        btnQuickReport.setFont(new Font("Tahoma", Font.PLAIN, 12));
        btnQuickView.setFont(new Font("Tahoma", Font.PLAIN, 12));

        btnQuickReport.setPreferredSize(new Dimension(190, 35));
        btnQuickView.setPreferredSize(new Dimension(190, 35));

        buttonPanel.add(btnQuickReport);
        buttonPanel.add(btnQuickView);

        welcomePanel.add(buttonPanel);

        add(welcomePanel, BorderLayout.NORTH);

        // REPORT STATISTICS
        JPanel statsSection = new JPanel(new BorderLayout(0, 15));

        statsSection.setBackground(new Color(240, 240, 240));

        JLabel statsHeader = new JLabel("Report Summary");

        statsHeader.setFont(new Font("Tahoma", Font.BOLD, 17));
        statsHeader.setForeground(Color.BLACK);

        statsSection.add(statsHeader, BorderLayout.NORTH);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 15, 15));

        cardsGrid.setBackground(new Color(240, 240, 240));

        lblTotalCount = new JLabel("0");
        lblPendingCount = new JLabel("0");
        lblInProgressCount = new JLabel("0");
        lblResolvedCount = new JLabel("0");

        cardsGrid.add(createStatCard("Total Reports", lblTotalCount));
        cardsGrid.add(createStatCard("Pending Reports", lblPendingCount));
        cardsGrid.add(createStatCard("In Progress", lblInProgressCount));
        cardsGrid.add(createStatCard("Resolved Reports", lblResolvedCount));

        statsSection.add(cardsGrid, BorderLayout.CENTER);

        add(statsSection, BorderLayout.CENTER);
    }

    // SIMPLE WINDOWS-STYLE STATISTICS PANELS
    private JPanel createStatCard(String labelText, JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(15, 18, 15, 18)
        ));

        JLabel title = new JLabel(labelText);

        title.setFont(new Font("Tahoma", Font.PLAIN, 13));
        title.setForeground(Color.DARK_GRAY);

        valueLabel.setFont(new Font("Tahoma", Font.BOLD, 26));
        valueLabel.setForeground(Color.BLACK);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // UPDATE STATISTICS FROM THE DATABASE/REPORT REPOSITORY
    public void updateStats(
            int total,
            int pending,
            int inProgress,
            int resolved) {

        lblTotalCount.setText(String.valueOf(total));
        lblPendingCount.setText(String.valueOf(pending));
        lblInProgressCount.setText(String.valueOf(inProgress));
        lblResolvedCount.setText(String.valueOf(resolved));
    }

    public JButton getBtnQuickReport() {
        return btnQuickReport;
    }

    public JButton getBtnQuickView() {
        return btnQuickView;
    }
}
