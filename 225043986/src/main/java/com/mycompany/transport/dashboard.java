package com.mycompany.transport;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class dashboard extends JFrame {

    // Color Palette matching your target mockup
    private static final Color NAVY_DARK = new Color(11, 37, 69);      // Header & Sidebar
    private static final Color NAVY_BTN = new Color(25, 58, 99);       // Sidebar buttons
    private static final Color NAVY_BTN_ACTIVE = new Color(41, 82, 134);
    private static final Color NAVY_BTN_HOVER = new Color(34, 71, 118);
    private static final Color NAVY_BTN_DISABLED = new Color(20, 44, 75);
    private static final Color BG_LIGHT = new Color(241, 244, 248);    // Main content background
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(218, 224, 232);
    private static final Color TEXT_PRIMARY = new Color(15, 35, 62);
    private static final Color TEXT_MUTED = new Color(100, 112, 128);

    // Dynamic Labels so you can update them from your database
    private JLabel lblWelcome;
    private JLabel lblTotalBookingsValue;
    private JLabel lblTotalVehiclesValue;
    private JLabel lblTotalPaymentsValue;

    private String currentUsername;
    private String currentRole;

    public dashboard() {
        this(resolveInitialUsername());
    }

    public dashboard(String username) {
        AppContext context = AppContext.getInstance();
        String effectiveUser = (username == null || username.isBlank())
                ? resolveInitialUsername()
                : username.trim();

        this.currentUsername = effectiveUser;
        String sessionRole = context.getCurrentRole();
        String resolvedRole = syncSessionFromDatabase(effectiveUser, sessionRole);

        this.currentRole = resolvedRole;
        context.setSession(this.currentUsername, this.currentRole);

        initUI(this.currentUsername);
    }

    private static String resolveInitialUsername() {
        String sessionUser = AppContext.getInstance().getCurrentUsername();
        return (sessionUser == null || sessionUser.isBlank()) ? "User" : sessionUser.trim();
    }

    private static String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        String trimmed = role.trim();
        if ("admin".equalsIgnoreCase(trimmed)) {
            return "Admin";
        }
        if ("driver".equalsIgnoreCase(trimmed)) {
            return "Driver";
        }
        if ("passenger".equalsIgnoreCase(trimmed)) {
            return "Passenger";
        }
        return trimmed;
    }

    private static String escapeLike(String input) {
        return input.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
    }

    private String syncSessionFromDatabase(String usernameOrInput, String existingRole) {
        String normalizedExisting = normalizeRole(existingRole);
        String prefixPattern = escapeLike(usernameOrInput) + ".%";

        String sql = "SELECT username, role FROM users "
                   + "WHERE LOWER(username) = LOWER(?) "
                   + "OR LOWER(username) LIKE LOWER(?) ESCAPE '\\\\' "
                   + "OR LOWER(email) = LOWER(?) "
                   + "OR LOWER(first_name) = LOWER(?) "
                   + "ORDER BY CASE WHEN LOWER(username) = LOWER(?) THEN 0 ELSE 1 END, user_id ASC "
                   + "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usernameOrInput);
            ps.setString(2, prefixPattern);
            ps.setString(3, usernameOrInput);
            ps.setString(4, usernameOrInput);
            ps.setString(5, usernameOrInput);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbUser = rs.getString("username");
                    if (dbUser != null && !dbUser.isBlank()) {
                        this.currentUsername = dbUser.trim();
                    }
                    String rawRole = rs.getString("role");
                    String dbRole = normalizeRole(rawRole);
                    System.out.println("DEBUG DASHBOARD -> input=" + usernameOrInput
                            + ", dbUser=" + this.currentUsername
                            + ", rawRole=" + rawRole
                            + ", normalizedRole=" + dbRole);
                    if (dbRole != null) {
                        return dbRole;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Dashboard DB role sync failed: " + e.getMessage());
        }

        return normalizedExisting != null ? normalizedExisting : "Passenger";
    }

    private void initUI(String username) {
        setTitle("Transport Booking System - Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(780, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. TOP HEADER BAR
        add(createHeaderPanel(username), BorderLayout.NORTH);

        // 2. LEFT NAVIGATION SIDEBAR
        add(createSidebarPanel(), BorderLayout.WEST);

        // 3. MAIN CONTENT AREA
        add(createMainContentPanel(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel(String username) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY_DARK);
        header.setPreferredSize(new Dimension(0, 72));
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left: System Title
        JLabel lblTitle = new JLabel("Transport Booking System");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(lblTitle, BorderLayout.WEST);

        // Right: Welcome text + role badge + Logout button
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        rightBox.setOpaque(false);

        lblWelcome = new JLabel("Welcome, " + username + " (" + getEffectiveRole() + ")");
        lblWelcome.setForeground(new Color(225, 232, 240));
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblDivider = new JLabel("|");
        lblDivider.setForeground(new Color(90, 115, 145));
        lblDivider.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(NAVY_BTN);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 105, 148), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btnLogout.addActionListener(e -> handleLogout());

        rightBox.add(lblWelcome);
        rightBox.add(lblDivider);
        rightBox.add(btnLogout);
        header.add(rightBox, BorderLayout.EAST);

        return header;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        JLabel lblMenu = new JLabel("MENU");
        lblMenu.setForeground(new Color(175, 192, 214));
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMenu.setBorder(new EmptyBorder(0, 4, 12, 0));
        sidebar.add(lblMenu);

        String[] menuItems = {
            "Dashboard",
            "Book Transport",
            "My Bookings",
            "Vehicles",
            "Routes",
            "Payments"
        };

        for (String item : menuItems) {
            boolean isActive = item.equals("Dashboard");
            boolean allowed = isDestinationAllowed(item);
            JButton btn = createSidebarButton(item, isActive, allowed);
            btn.addActionListener(e -> handleNavigation(item));
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (LoginHandler.canAccessBookedForm()) {
            JButton btnBooked = createSidebarButton("Booked Passengers", false, true);
            btnBooked.addActionListener(e -> handleNavigation("Booked Passengers"));
            sidebar.add(btnBooked);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton createSidebarButton(String text, boolean isActive, boolean allowed) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(180, 42));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setEnabled(allowed);

        if (!allowed) {
            btn.setBackground(NAVY_BTN_DISABLED);
            btn.setForeground(new Color(130, 148, 170));
            btn.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            btn.setToolTipText("Restricted for " + getEffectiveRole() + " role");
            btn.setBorder(new CompoundBorder(
                    new LineBorder(new Color(38, 64, 96), 1, true),
                    new EmptyBorder(8, 14, 8, 14)
            ));
            return btn;
        }

        btn.setForeground(Color.WHITE);
        btn.setBackground(isActive ? NAVY_BTN_ACTIVE : NAVY_BTN);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(isActive ? new Color(110, 150, 200) : NAVY_BTN, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));

        if (!isActive) {
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (btn.isEnabled()) {
                        btn.setBackground(NAVY_BTN_HOVER);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (btn.isEnabled()) {
                        btn.setBackground(NAVY_BTN);
                    }
                }
            });
        }
        return btn;
    }

    private JPanel createMainContentPanel() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBackground(BG_LIGHT);
        main.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Section 1: Dashboard Overview
        JLabel lblOverview = new JLabel("Dashboard Overview");
        lblOverview.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblOverview.setForeground(TEXT_PRIMARY);
        lblOverview.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(lblOverview);
        main.add(Box.createRigidArea(new Dimension(0, 14)));

        // 3 Stat Cards in a horizontal row
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        cardsRow.setOpaque(false);
        cardsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        lblTotalBookingsValue = new JLabel("00");
        lblTotalVehiclesValue = new JLabel("00");
        lblTotalPaymentsValue = new JLabel("00");

        cardsRow.add(createStatCard(lblTotalBookingsValue, "Total Bookings"));
        cardsRow.add(createStatCard(lblTotalVehiclesValue, "Total Vehicles"));
        cardsRow.add(createStatCard(lblTotalPaymentsValue, "Total Payments"));

        main.add(cardsRow);
        main.add(Box.createRigidArea(new Dimension(0, 28)));

        // Section 2: Quick Actions
        JLabel lblQuickActions = new JLabel("Quick Actions");
        lblQuickActions.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblQuickActions.setForeground(TEXT_PRIMARY);
        lblQuickActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(lblQuickActions);
        main.add(Box.createRigidArea(new Dimension(0, 14)));

        JButton btnNewBooking = createQuickActionButton("+  New Booking", isDestinationAllowed("Book Transport"));
        btnNewBooking.addActionListener(e -> handleNavigation("Book Transport"));
        main.add(btnNewBooking);
        main.add(Box.createRigidArea(new Dimension(0, 12)));

        JButton btnViewBookings = createQuickActionButton("View Bookings", isDestinationAllowed("My Bookings"));
        btnViewBookings.addActionListener(e -> handleNavigation("My Bookings"));
        main.add(btnViewBookings);
        main.add(Box.createRigidArea(new Dimension(0, 28)));

        // Section 3: Recent Activity Panel
        JPanel recentPanel = new JPanel(new BorderLayout());
        recentPanel.setBackground(CARD_WHITE);
        recentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        recentPanel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));

        JLabel lblRecent = new JLabel("Recent Activity");
        lblRecent.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblRecent.setForeground(TEXT_PRIMARY);

        JLabel lblEmptyActivity = new JLabel("No recent bookings or transactions to display.");
        lblEmptyActivity.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEmptyActivity.setForeground(TEXT_MUTED);
        lblEmptyActivity.setBorder(new EmptyBorder(8, 0, 0, 0));

        recentPanel.add(lblRecent, BorderLayout.NORTH);
        recentPanel.add(lblEmptyActivity, BorderLayout.CENTER);
        main.add(recentPanel);

        main.add(Box.createVerticalGlue());
        return main;
    }

    private JPanel createStatCard(JLabel valueLabel, String titleText) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(18, 20, 18, 20)
        ));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(TEXT_PRIMARY);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(titleText);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(TEXT_MUTED);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(lblTitle);

        return card;
    }

    private JButton createQuickActionButton(String text, boolean allowed) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setPreferredSize(new Dimension(500, 50));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setEnabled(allowed);

        if (!allowed) {
            btn.setBackground(new Color(235, 238, 242));
            btn.setForeground(TEXT_MUTED);
            btn.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            btn.setToolTipText("Restricted for " + getEffectiveRole() + " role");
            btn.setBorder(new CompoundBorder(
                    new LineBorder(BORDER_GRAY, 1, true),
                    new EmptyBorder(12, 20, 12, 20)
            ));
            return btn;
        }

        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(CARD_WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(12, 20, 12, 20)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(new Color(248, 250, 252));
                    btn.setBorder(new CompoundBorder(
                            new LineBorder(NAVY_BTN_ACTIVE, 1, true),
                            new EmptyBorder(12, 20, 12, 20)
                    ));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(CARD_WHITE);
                    btn.setBorder(new CompoundBorder(
                            new LineBorder(BORDER_GRAY, 1, true),
                            new EmptyBorder(12, 20, 12, 20)
                    ));
                }
            }
        });

        return btn;
    }

    // Call this method from your database logic to update dashboard numbers
    public void updateStats(int totalBookings, int totalVehicles, String totalPayments) {
        lblTotalBookingsValue.setText(String.format("%02d", totalBookings));
        lblTotalVehiclesValue.setText(String.format("%02d", totalVehicles));
        lblTotalPaymentsValue.setText(totalPayments);
    }

    private String getEffectiveRole() {
        String contextRole = normalizeRole(AppContext.getInstance().getCurrentRole());
        if (contextRole != null) {
            currentRole = contextRole;
            return contextRole;
        }
        return currentRole != null ? currentRole : "Passenger";
    }

    private boolean isDestinationAllowed(String destination) {
        String role = getEffectiveRole();
        if ("Booked Passengers".equals(destination)) {
            return LoginHandler.canAccessBookedForm();
        }
        if ("Admin".equalsIgnoreCase(role)) {
            return true;
        }
        if ("Passenger".equalsIgnoreCase(role)) {
            return !"Vehicles".equals(destination) && !"Routes".equals(destination);
        }
        if ("Driver".equalsIgnoreCase(role)) {
            return "Vehicles".equals(destination) || "Routes".equals(destination);
        }
        return false;
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            AppContext context = AppContext.getInstance();
            context.clearSession();
            context.openLogin(this);
        }
    }

    private void handleNavigation(String destination) {
        if (destination == null) {
            return;
        }
        if (!isDestinationAllowed(destination)) {
            String message = "Booked Passengers".equals(destination)
                    ? "Access denied: Booked Passengers is only available to Admin users."
                    : "Driver".equalsIgnoreCase(getEffectiveRole())
                            ? "Access denied: Driver can only access Vehicles and Routes."
                            : "Access denied: " + getEffectiveRole() + " cannot access " + destination + ".";
            JOptionPane.showMessageDialog(this,
                    message,
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String currentUser = getCurrentUsername();
        AppContext context = AppContext.getInstance();
        context.setSession(currentUser, getEffectiveRole());

        switch (destination) {
            case "Dashboard":
                // Already on Dashboard
                break;
            case "Book Transport":
                context.openBooking(this);
                break;
            case "My Bookings":
                context.openMyBookings(this);
                break;
            case "Vehicles":
                new vehicleform().setVisible(true);
                this.dispose();
                break;
            case "Routes":
                new routeform().setVisible(true);
                this.dispose();
                break;
            case "Payments":
                context.openPayment(this);
                break;
            case "Booked Passengers":
                LoginHandler.openBookedForm(this);
                break;
            default:
                JOptionPane.showMessageDialog(this,
                        destination + " page coming soon!",
                        "Navigation",
                        JOptionPane.INFORMATION_MESSAGE);
                break;
        }
    }

    private String getCurrentUsername() {
        if (lblWelcome != null && lblWelcome.getText() != null) {
            String text = lblWelcome.getText().trim();
            if (text.startsWith("Welcome,")) {
                String name = text.substring("Welcome,".length()).trim();
                int parenIndex = name.indexOf(" (");
                if (parenIndex > 0) {
                    name = name.substring(0, parenIndex).trim();
                }
                if (!name.isEmpty()) {
                    return name;
                }
            }
        }
        String sessionUser = AppContext.getInstance().getCurrentUsername();
        if (sessionUser != null && !sessionUser.isBlank()) {
            return sessionUser.trim();
        }
        return (currentUsername == null || currentUsername.isBlank()) ? "User" : currentUsername;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> AppContext.getInstance().openDashboard(null, "User"));
    }
}