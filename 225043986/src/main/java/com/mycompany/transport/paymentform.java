package com.mycompany.transport;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class paymentform extends JFrame {

    private static final Color DEEP_BLUE = new Color(0x08, 0x35, 0x82);
    private static final Color MID_BLUE = new Color(0x1E, 0x5B, 0xC6);
    private static final Color SOFT_BG = new Color(0xE8, 0xF2, 0xFC);
    private static final Color PILL_BG = new Color(0xD8, 0xE8, 0xFA);
    private static final Color BORDER_BLUE = new Color(0x6C, 0xA3, 0xDF);

    private final Integer bookingId;
    private final double amountRwf;
    private final JFrame previousFrame;

    private JComboBox<String> cmbPaymentMethod;
    private JTextField txtStatus;
    private JButton btnPay;
    private JButton btnClear;
    private JButton btnBack;

    public paymentform() {
        this(null, 0.0, null);
    }

    public paymentform(Integer bookingId, double amountRwf, JFrame previousFrame) {
        this.bookingId = bookingId;
        this.amountRwf = amountRwf;
        this.previousFrame = previousFrame;

        setTitle("Payment Form");
        setSize(860, 540);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(SOFT_BG);
        setContentPane(root);

        // Top Banner
        root.add(createBannerPanel(), BorderLayout.NORTH);

        // Main Content Area
        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setBackground(SOFT_BG);
        body.setBorder(new EmptyBorder(18, 24, 22, 24));
        root.add(body, BorderLayout.CENTER);

        // Section Header Pill: "Payment Details"
        RoundedPanel sectionPill = new RoundedPanel(14, DEEP_BLUE, DEEP_BLUE);
        sectionPill.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        sectionPill.add(new CardIcon(Color.WHITE, DEEP_BLUE, 28, 19));

        JLabel lblSection = new JLabel("Payment Details");
        lblSection.setForeground(Color.WHITE);
        lblSection.setFont(new Font("SansSerif", Font.BOLD, 18));
        sectionPill.add(lblSection);
        body.add(sectionPill, BorderLayout.NORTH);

        // Center Split: Left Form + Right Terminal Illustration
        JPanel centerSplit = new JPanel(new BorderLayout(20, 0));
        centerSplit.setOpaque(false);
        centerSplit.add(createFormAndActionsPanel(), BorderLayout.CENTER);
        centerSplit.add(createTerminalGraphicPanel(), BorderLayout.EAST);
        body.add(centerSplit, BorderLayout.CENTER);
    }

    private JPanel createBannerPanel() {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, DEEP_BLUE, w, h, MID_BLUE));
                g2.fillRect(0, 0, w, h);

                // Subtle wave accent along bottom edge
                g2.setColor(new Color(255, 255, 255, 42));
                g2.fillOval(-60, h - 42, w / 2, 80);
                g2.fillOval(w / 3, h - 30, w, 75);
                g2.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(0, 118));
        banner.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left: Bus/Card emblem + Title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        left.setOpaque(false);
        left.add(new CardIcon(Color.WHITE, DEEP_BLUE, 66, 46));

        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        JLabel lblTitle = new JLabel("Transport Booking System");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel lblSubtitle = new JLabel("Payment Details");
        lblSubtitle.setForeground(new Color(0xE0, 0xF2, 0xFE));
        lblSubtitle.setFont(new Font("SansSerif", Font.ITALIC, 20));

        titles.add(lblTitle, BorderLayout.NORTH);
        titles.add(lblSubtitle, BorderLayout.SOUTH);
        left.add(titles);

        banner.add(left, BorderLayout.WEST);
        banner.add(new BusGraphicPanel(), BorderLayout.EAST);

        return banner;
    }

    private JPanel createFormAndActionsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 24));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(10, 4, 0, 4));

        // Fields
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblMethod = new JLabel("Payment Method:");
        lblMethod.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblMethod.setForeground(new Color(0x0F, 0x17, 0x2A));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        formGrid.add(lblMethod, gbc);

        cmbPaymentMethod = new JComboBox<>(new String[]{"Bank", "Bank Card", "MoMo"});
        cmbPaymentMethod.setFont(new Font("SansSerif", Font.PLAIN, 16));
        cmbPaymentMethod.setBackground(Color.WHITE);
        cmbPaymentMethod.setPreferredSize(new Dimension(0, 44));
        cmbPaymentMethod.setBorder(BorderFactory.createLineBorder(BORDER_BLUE, 2));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        formGrid.add(cmbPaymentMethod, gbc);

        JLabel lblStatus = new JLabel("Payment Status:");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblStatus.setForeground(new Color(0x0F, 0x17, 0x2A));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        formGrid.add(lblStatus, gbc);

        txtStatus = new JTextField("Pending");
        txtStatus.setEditable(false);
        txtStatus.setFocusable(false);
        txtStatus.setHorizontalAlignment(SwingConstants.CENTER);
        txtStatus.setFont(new Font("SansSerif", Font.BOLD, 18));
        txtStatus.setForeground(DEEP_BLUE);
        txtStatus.setBackground(PILL_BG);
        txtStatus.setPreferredSize(new Dimension(0, 48));
        txtStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 2),
                new EmptyBorder(6, 12, 6, 12)
        ));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        formGrid.add(txtStatus, gbc);

        wrapper.add(formGrid, BorderLayout.NORTH);

        // Action Buttons: Pay | Clear | Back
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        buttons.setOpaque(false);

        btnPay = createActionButton("Pay", DEEP_BLUE, Color.WHITE, true);
        btnPay.addActionListener(this::handlePay);

        btnClear = createActionButton("Clear", PILL_BG, DEEP_BLUE, false);
        btnClear.addActionListener(e -> clearForm());

        btnBack = createActionButton("Back", DEEP_BLUE, Color.WHITE, false);
        btnBack.addActionListener(e -> handleBack());

        buttons.add(btnPay);
        buttons.add(btnClear);
        buttons.add(btnBack);

        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    private JButton createActionButton(String text, Color bg, Color fg, boolean withCardIcon) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 17));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(168, 52));
        if (withCardIcon) {
            btn.setIcon(new CardIcon(fg, bg, 26, 18));
            btn.setIconTextGap(10);
        }
        return btn;
    }

    private void handlePay(ActionEvent evt) {
        String method = (String) cmbPaymentMethod.getSelectedItem();
        if (method == null || method.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please select a payment method.");
            return;
        }

        String reference = switch (method) {
            case "MoMo" -> JOptionPane.showInputDialog(this, "Enter MoMo phone number (e.g. 078xxxxxxx):");
            case "Bank Card" -> JOptionPane.showInputDialog(this, "Enter last 4 digits of card:");
            default -> JOptionPane.showInputDialog(this, "Enter bank transfer reference:");
        };

        if (reference == null) {
            return; // User cancelled
        }
        reference = reference.trim();
        if (reference.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Payment reference is required.");
            return;
        }

        String dbMethod = "MoMo".equals(method) ? "Mobile Money" : method;
        boolean saved = persistPayment(dbMethod, "Paid", reference);
        if (!saved) {
            return;
        }

        txtStatus.setText("Paid");
        txtStatus.setBackground(new Color(0xDC, 0xFC, 0xE7));
        txtStatus.setForeground(new Color(0x16, 0x65, 0x34));
        cmbPaymentMethod.setEnabled(false);
        btnPay.setEnabled(false);

        JOptionPane.showMessageDialog(
                this,
                "Payment confirmed via " + method + (amountRwf > 0 ? " (RWF " + amountRwf + ")" : "") + ".",
                "Payment Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private Connection openConnection() throws SQLException {
        try {
            return DatabaseConnection.getConnection();
        } catch (Throwable ignored) {
            String url = "jdbc:mysql://localhost:3306/transport_booking_db?useSSL=false&serverTimezone=UTC";
            return DriverManager.getConnection(url, "root", "");
        }
    }

    private boolean persistPayment(String method, String status, String reference) {
        if (bookingId == null) {
            return true; // Standalone preview mode
        }

        String sqlPrimary = "INSERT INTO payments "
                + "(payment_reference, booking_id, user_id, amount_rwf, payment_method, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlFallback = "INSERT INTO payments "
                + "(booking_id, user_id, amount_rwf, payment_method, status, payment_reference) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = openConnection()) {
            try (PreparedStatement pst = con.prepareStatement(sqlPrimary)) {
                pst.setString(1, reference);
                pst.setInt(2, bookingId);
                pst.setInt(3, 1);
                pst.setDouble(4, amountRwf);
                pst.setString(5, method);
                pst.setString(6, status);
                pst.executeUpdate();
                return true;
            } catch (SQLException ex) {
                try (PreparedStatement pst = con.prepareStatement(sqlFallback)) {
                    pst.setInt(1, bookingId);
                    pst.setInt(2, 1);
                    pst.setDouble(3, amountRwf);
                    pst.setString(4, method);
                    pst.setString(5, status);
                    pst.setString(6, reference);
                    pst.executeUpdate();
                    return true;
                } catch (SQLException retryEx) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Failed to record payment:\n" + retryEx.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return false;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to record payment:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    private void clearForm() {
        cmbPaymentMethod.setEnabled(true);
        cmbPaymentMethod.setSelectedIndex(0);
        txtStatus.setText("Pending");
        txtStatus.setBackground(PILL_BG);
        txtStatus.setForeground(DEEP_BLUE);
        btnPay.setEnabled(true);
    }

    private void handleBack() {
        if (previousFrame != null) {
            previousFrame.setLocationRelativeTo(this);
            previousFrame.setVisible(true);
        }
        dispose();
    }

    private JPanel createTerminalGraphicPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Soft glow backdrop
                g2.setColor(new Color(0xC7, 0xDF, 0xF9));
                g2.fillOval(w / 2 - 125, h / 2 - 125, 250, 250);

                // POS Terminal body
                int tx = w / 2 - 35;
                int ty = h / 2 - 125;
                g2.setColor(new Color(0x1E, 0x29, 0x3B));
                g2.fillRoundRect(tx, ty, 125, 195, 22, 22);

                // Screen
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(tx + 14, ty + 16, 97, 86, 12, 12);

                // Checkmark badge
                g2.setColor(MID_BLUE);
                g2.fillOval(tx + 44, ty + 26, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(tx + 53, ty + 45, tx + 60, ty + 52);
                g2.drawLine(tx + 60, ty + 52, tx + 72, ty + 37);

                g2.setColor(DEEP_BLUE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString("Pay Securely", tx + 24, ty + 84);

                // Keypad dots
                g2.setColor(new Color(0x47, 0x55, 0x69));
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        g2.fillRoundRect(tx + 20 + c * 30, ty + 116 + r * 20, 22, 13, 4, 4);
                    }
                }

                // Foreground card
                int cx = w / 2 - 120;
                int cy = h / 2 + 12;
                g2.setPaint(new GradientPaint(cx, cy, MID_BLUE, cx + 195, cy + 110, DEEP_BLUE));
                g2.fillRoundRect(cx, cy, 195, 112, 16, 16);

                // Chip
                g2.setColor(new Color(0xF5, 0x9E, 0x0B));
                g2.fillRoundRect(cx + 22, cy + 28, 34, 24, 5, 5);

                // Card number
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString("1234 5678 9012 3456", cx + 22, cy + 84);

                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(295, 0));
        return panel;
    }

    private static final class BusGraphicPanel extends JPanel {
        BusGraphicPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(220, 86));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(0x0F, 0x17, 0x2A, 55));
            g2.fillOval(18, 66, 185, 16);

            g2.setColor(new Color(0xE0, 0xF2, 0xFE));
            g2.fillRoundRect(16, 12, 188, 56, 16, 16);

            g2.setColor(DEEP_BLUE);
            g2.fillRoundRect(24, 20, 32, 22, 5, 5);
            g2.fillRoundRect(62, 20, 32, 22, 5, 5);
            g2.fillRoundRect(100, 20, 32, 22, 5, 5);
            g2.fillRoundRect(138, 20, 46, 22, 5, 5);

            g2.setColor(new Color(0x0F, 0x17, 0x2A));
            g2.fillOval(42, 54, 24, 24);
            g2.fillOval(154, 54, 24, 24);
            g2.dispose();
        }
    }

    private static final class CardIcon extends JPanel implements Icon {
        private final Color fill;
        private final Color stripe;
        private final int iconWidth;
        private final int iconHeight;

        CardIcon(Color fill, Color stripe, int w, int h) {
            this.fill = fill;
            this.stripe = stripe;
            this.iconWidth = w;
            this.iconHeight = h;
            setOpaque(false);
            setPreferredSize(new Dimension(w, h));
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(x, y, iconWidth, iconHeight, 6, 6);
            g2.setColor(stripe);
            g2.fillRect(x, y + Math.max(3, iconHeight / 4), iconWidth, Math.max(3, iconHeight / 5));
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return iconWidth;
        }

        @Override
        public int getIconHeight() {
            return iconHeight;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintIcon(this, g, 0, 0);
        }
    }

    private static final class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;
        private final Color border;

        RoundedPanel(int radius, Color bg, Color border) {
            this.radius = radius;
            this.bg = bg;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new paymentform().setVisible(true));
    }
}