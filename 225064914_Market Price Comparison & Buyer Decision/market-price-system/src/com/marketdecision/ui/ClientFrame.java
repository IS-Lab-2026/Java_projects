package com.marketdecision.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.marketdecision.model.ShopCategory;
import com.marketdecision.model.UserAccount;

public class ClientFrame extends JFrame {
    private static final Color BG_APP = new Color(0xF4, 0xF6, 0xF9);
    private static final Color ACCENT = new Color(0x0F, 0x76, 0x6E);

    private final UserAccount user;

    public ClientFrame(UserAccount user) {
        super("Client Buyer Portal — " + user.fullName());
        this.user = user;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);
        setLayout(new BorderLayout(0, 12));

        add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("  Browse & Compare  ", buildBrowsePanel());
        tabs.addTab("  Basket & Delivery Routing  ", buildRoutingPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Buyer Decision Portal — " + user.fullName());
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        String locText = (user.lat() != null && user.lng() != null)
                ? String.format("Zone: %s (%.4f, %.4f)", user.zoneId(), user.lat(), user.lng())
                : "Zone: " + user.zoneId();
        right.add(new JLabel(locText));

        JButton logoutBtn = new JButton("Switch Account");
        logoutBtn.setBackground(ACCENT);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(logoutBtn);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildBrowsePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        panel.setBackground(BG_APP);
        panel.add(new JLabel("Category Filter:"));
        panel.add(new JComboBox<>(ShopCategory.values()));
        panel.add(new JLabel("Location-adjusted price table next."));
        return panel;
    }

    private JPanel buildRoutingPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        panel.setBackground(BG_APP);
        panel.add(new JLabel("Single-wholesaler vs. split-basket combined totals next."));
        return panel;
    }
}