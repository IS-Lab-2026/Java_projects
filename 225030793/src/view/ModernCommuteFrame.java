/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 * @author Gueest
 */
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ModernCommuteFrame extends JFrame {

    private static final Color BG_APP = new Color(244, 246, 251);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color BORDER_SOFT = new Color(226, 232, 240);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainCardPanel = new JPanel(cardLayout);

    // Navigation buttons (Home, Routes, Budget & Insights)
    public final JButton navHomeBtn = createNavButton("Home");
    public final JButton navRoutesBtn = createNavButton("Routes");
    public final JButton navInsightsBtn = createNavButton("Budget & Insights");

    // Home card components
    public final JLabel homeMonthSpendLabel = new JLabel("RWF 0");
    public final JLabel homeRidesLabel = new JLabel("0 rides");
    public final JLabel homeRemainingBudgetLabel = new JLabel("No budget set");

    public final JComboBox<String> routeCombo = new JComboBox<>();
    public final JTextField fromField = createInputField("Origin (auto-filled or type)");
    public final JTextField toField = createInputField("Destination (auto-filled or type)");
    public final JTextField fareInputField = createInputField("Enter fare in RWF (e.g. 500)");
    public final JRadioButton oneWayRadio = new JRadioButton("One Way", true);
    public final JRadioButton roundTripRadio = new JRadioButton("Round Trip");
    public final JRadioButton tapGoRadio = new JRadioButton("Tap&Go", true);
    public final JRadioButton momoRadio = new JRadioButton("MoMo");
    public final JRadioButton cashRadio = new JRadioButton("Cash");
    public final JTextField noteField = createInputField("Optional note (e.g. morning rush)");
    public final JButton logCommuteBtn = createPrimaryButton("Log Commute", PRIMARY);

    // Routes card components (with Map-style location pickers)
    public final JTextField newOriginField = createInputField("From (e.g. Gikondo)");
    public final JButton pickOriginBtn = createSecondaryButton("Map From");
    public final JTextField newDestField = createInputField("To (e.g. Nyabugogo)");
    public final JButton pickDestBtn = createSecondaryButton("Map To");
    public final JTextField newFareField = createInputField("Fare (RWF)");
    public final JComboBox<String> newRoutePaymentCombo = new JComboBox<>(
            new String[]{"Tap&Go", "MoMo", "Cash"}
    );
    public final JButton saveRouteBtn = createPrimaryButton("Save Route", PRIMARY);
    public final JButton deleteRouteBtn = createPrimaryButton("Delete Selected Route", DANGER);
    public final JTable routesTable = new JTable(new DefaultTableModel(
            new Object[]{"From", "To", "Fare (RWF)", "Payment", "Date"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    });

    // Budget & Insights card components
    public final JLabel insightMonthLabel = new JLabel("RWF 0");
    public final JLabel insightBudgetLabel = new JLabel("Not set");
    public final JLabel insightRemainingLabel = new JLabel("No budget set");
    public final JTextField budgetInputField = createInputField("Enter or change monthly budget in RWF");
    public final JButton savePrefsBtn = createPrimaryButton("Update Budget", PRIMARY);

    public ModernCommuteFrame() {
        setTitle("TransitFare & Commute Log");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 650);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);

        groupRadioButtons();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_APP);

        mainCardPanel.setBackground(BG_APP);
        mainCardPanel.setBorder(new EmptyBorder(18, 22, 12, 22));
        mainCardPanel.add(buildHomeCard(), "home");
        mainCardPanel.add(buildRoutesCard(), "routes");
        mainCardPanel.add(buildInsightsCard(), "insights");

        root.add(mainCardPanel, BorderLayout.CENTER);
        root.add(buildNavBar(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    public void showCard(String cardName) {
        cardLayout.show(mainCardPanel, cardName);
        highlightNavButton(cardName);
    }

    private void highlightNavButton(String activeCard) {
        styleNav(navHomeBtn, "home".equals(activeCard));
        styleNav(navRoutesBtn, "routes".equals(activeCard));
        styleNav(navInsightsBtn, "insights".equals(activeCard));
    }

    private void styleNav(JButton btn, boolean active) {
        btn.setBackground(active ? PRIMARY : BG_CARD);
        btn.setForeground(active ? Color.WHITE : TEXT_DARK);
        btn.setBorder(BorderFactory.createLineBorder(active ? PRIMARY : BORDER_SOFT, 1, true));
    }

    private void groupRadioButtons() {
        ButtonGroup journeyGroup = new ButtonGroup();
        journeyGroup.add(oneWayRadio);
        journeyGroup.add(roundTripRadio);

        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(tapGoRadio);
        paymentGroup.add(momoRadio);
        paymentGroup.add(cashRadio);

        for (JRadioButton rb : new JRadioButton[]{
            oneWayRadio, roundTripRadio, tapGoRadio, momoRadio, cashRadio
        }) {
            rb.setOpaque(false);
            rb.setForeground(TEXT_DARK);
            rb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        }
    }

    private JPanel buildHomeCard() {
        JPanel container = new JPanel(new BorderLayout(0, 14));
        container.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Commute Home");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        JLabel subtitle = new JLabel("Track monthly spend, rides, and remaining budget");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statsRow.setOpaque(false);

        homeMonthSpendLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        homeMonthSpendLabel.setForeground(PRIMARY);
        statsRow.add(createStatCard("Spent This Month", homeMonthSpendLabel));

        homeRidesLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        homeRidesLabel.setForeground(TEXT_DARK);
        statsRow.add(createStatCard("Rides Logged", homeRidesLabel));

        homeRemainingBudgetLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        homeRemainingBudgetLabel.setForeground(new Color(21, 128, 61));
        statsRow.add(createStatCard("Remaining Budget", homeRemainingBudgetLabel));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(statsRow, BorderLayout.CENTER);

        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        formCard.add(createFieldLabel("Saved Route"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weightx = 0.75;
        routeCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        routeCombo.setBackground(Color.WHITE);
        formCard.add(routeCombo, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        formCard.add(createFieldLabel("From"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.25;
        formCard.add(fromField, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.25;
        formCard.add(createFieldLabel("To"), gbc);

        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.25;
        formCard.add(toField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(createFieldLabel("Price Paid (RWF)"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        formCard.add(fareInputField, gbc);

        gbc.gridx = 2; gbc.gridy = 2;
        formCard.add(createFieldLabel("Journey"), gbc);

        JPanel journeyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        journeyPanel.setOpaque(false);
        journeyPanel.add(oneWayRadio);
        journeyPanel.add(roundTripRadio);
        gbc.gridx = 3; gbc.gridy = 2;
        formCard.add(journeyPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(createFieldLabel("Payment"), gbc);

        JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        paymentPanel.setOpaque(false);
        paymentPanel.add(tapGoRadio);
        paymentPanel.add(momoRadio);
        paymentPanel.add(cashRadio);
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 3;
        formCard.add(paymentPanel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 4;
        formCard.add(createFieldLabel("Note"), gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2;
        formCard.add(noteField, gbc);

        gbc.gridx = 3; gbc.gridy = 4; gbc.gridwidth = 1;
        formCard.add(logCommuteBtn, gbc);

        container.add(topSection, BorderLayout.NORTH);
        container.add(formCard, BorderLayout.CENTER);
        return container;
    }

    private JPanel buildRoutesCard() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);

        JLabel title = new JLabel("Saved Routes");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        container.add(title, BorderLayout.NORTH);

        JPanel routesCard = createCardPanel();
        routesCard.setLayout(new BorderLayout(0, 12));

        // 2-row form so Origin/Dest + Map pickers + Fare/Payment/Save fit cleanly
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: From + Map From | To + Map To
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        addPanel.add(newOriginField, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.15;
        addPanel.add(pickOriginBtn, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.35;
        addPanel.add(newDestField, gbc);

        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.15;
        addPanel.add(pickDestBtn, gbc);

        // Row 2: Fare | Payment | Save Route
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        addPanel.add(newFareField, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 0.45;
        newRoutePaymentCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        newRoutePaymentCombo.setBackground(Color.WHITE);
        newRoutePaymentCombo.setPreferredSize(new Dimension(140, 34));
        addPanel.add(newRoutePaymentCombo, gbc);

        gbc.gridx = 3; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.20;
        addPanel.add(saveRouteBtn, gbc);

        routesTable.setRowHeight(26);
        routesTable.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel routesBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        routesBottom.setOpaque(false);
        deleteRouteBtn.setPreferredSize(new Dimension(190, 34));
        routesBottom.add(deleteRouteBtn);

        routesCard.add(addPanel, BorderLayout.NORTH);
        routesCard.add(new JScrollPane(routesTable), BorderLayout.CENTER);
        routesCard.add(routesBottom, BorderLayout.SOUTH);

        container.add(routesCard, BorderLayout.CENTER);
        return container;
    }

    private JPanel buildInsightsCard() {
        JPanel container = new JPanel(new BorderLayout(0, 14));
        container.setOpaque(false);

        JLabel title = new JLabel("Budget & Monthly Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        container.add(title, BorderLayout.NORTH);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statsRow.setOpaque(false);

        insightMonthLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        insightMonthLabel.setForeground(PRIMARY);
        statsRow.add(createStatCard("Spent This Month", insightMonthLabel));

        insightBudgetLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        insightBudgetLabel.setForeground(TEXT_DARK);
        statsRow.add(createStatCard("Monthly Budget", insightBudgetLabel));

        insightRemainingLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        insightRemainingLabel.setForeground(new Color(21, 128, 61));
        statsRow.add(createStatCard("Remaining Balance", insightRemainingLabel));

        JPanel budgetCard = createCardPanel();
        budgetCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));
        budgetCard.add(createFieldLabel("Set / Change Monthly Budget (RWF):"));
        budgetInputField.setPreferredSize(new Dimension(240, 34));
        budgetCard.add(budgetInputField);
        budgetCard.add(savePrefsBtn);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(budgetCard, BorderLayout.CENTER);

        container.add(center, BorderLayout.CENTER);
        return container;
    }

    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new GridLayout(1, 3, 12, 0));
        nav.setBackground(BG_CARD);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SOFT),
                new EmptyBorder(10, 22, 10, 22)
        ));
        nav.add(navHomeBtn);
        nav.add(navRoutesBtn);
        nav.add(navInsightsBtn);
        return nav;
    }

    private JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        return p;
    }

    private JPanel createStatCard(String labelText, JLabel valueLabel) {
        JPanel p = createCardPanel();
        p.setLayout(new BorderLayout(0, 6));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT_MUTED);
        p.add(lbl, BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private JTextField createInputField(String tooltip) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(150, 34));
        tf.setToolTipText(tooltip);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(110, 36));
        return btn;
    }

    private JButton createPrimaryButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 34));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        Component c = btn;
        c.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(BG_APP);
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(96, 34));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1, true));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}