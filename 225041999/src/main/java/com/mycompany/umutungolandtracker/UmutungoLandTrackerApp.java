package com.mycompany.umutungolandtracker;

import com.mycompany.umutungolandtracker.config.DatabaseConnection;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class UmutungoLandTrackerApp extends JFrame {

    private static final Color NAVY = new Color(0x1E, 0x29, 0x3B);
    private static final Color GREEN = new Color(0x15, 0x80, 0x3D);
    private static final Color BLUE = new Color(0x1D, 0x4E, 0xD8);
    private static final Color RED = new Color(0xB9, 0x1C, 0x1C);
    private static final Color SLATE = new Color(0x47, 0x55, 0x69);
    private static final Color BG = new Color(0xF8, 0xFA, 0xFC);

    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);

    private final JLabel lblPlotsCount = new JLabel("0");
    private final JLabel lblTotalValue = new JLabel("0");
    private final JLabel lblPaidTotal = new JLabel("0");
    private final JLabel lblBalanceTotal = new JLabel("0");
    private final JLabel lblDbStatus = new JLabel("● Checking...");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Code", "Owner", "Location", "Area", "Total", "Paid", "Balance", "Status"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtCode = new JTextField(8);
    private final JTextField txtOwner = new JTextField(12);
    private final JTextField txtLocation = new JTextField(10);
    private final JTextField txtArea = new JTextField(6);
    private final JTextField txtPrice = new JTextField(10);

    private final JTextField txtAmount = new JTextField(9);
    private final JTextField txtReceipt = new JTextField(10);
    private final JComboBox<String> cmbMethod = new JComboBox<>(
            new String[]{"MTN_MOMO", "AIRTEL_MONEY", "BANK_TRANSFER", "CASH"});

    public UmutungoLandTrackerApp() {
        super("◫ Umutungo Land Payment & Record Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1160, 620);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildNavBar(), BorderLayout.NORTH);

        body.add(buildHomePanel(), "HOME");
        body.add(buildWorkspacePanel(), "WORKSPACE");
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        cards.show(body, "HOME");
        refreshSummaryAndPlots();
    }

    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(NAVY);
        nav.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        JButton btnHome = navButton("⌂ Home");
        JButton btnWork = navButton("◫ Plots & Payments");
        btnHome.addActionListener(e -> {
            refreshSummaryAndPlots();
            cards.show(body, "HOME");
        });
        btnWork.addActionListener(e -> {
            refreshSummaryAndPlots();
            cards.show(body, "WORKSPACE");
        });

        left.add(btnHome);
        left.add(btnWork);

        lblDbStatus.setForeground(new Color(0x86, 0xEF, 0xAC));
        lblDbStatus.setFont(lblDbStatus.getFont().deriveFont(Font.BOLD, 12f));

        nav.add(left, BorderLayout.WEST);
        nav.add(lblDbStatus, BorderLayout.EAST);
        return nav;
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0x33, 0x41, 0x55));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private JPanel buildHomePanel() {
        JPanel home = new JPanel(new BorderLayout(16, 16));
        home.setBackground(BG);
        home.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel hero = new JPanel(new BorderLayout(4, 4));
        hero.setOpaque(false);
        JLabel title = new JLabel("Umutungo Land Payment & Record Tracker");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Track plots, installment balances, receipt history, and mobile money references.");
        subtitle.setForeground(SLATE);
        hero.add(title, BorderLayout.NORTH);
        hero.add(subtitle, BorderLayout.CENTER);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.setOpaque(false);
        stats.add(statCard("Registered Plots", lblPlotsCount, NAVY));
        stats.add(statCard("Portfolio Value (RWF)", lblTotalValue, BLUE));
        stats.add(statCard("Collected (RWF)", lblPaidTotal, GREEN));
        stats.add(statCard("Remaining Balance (RWF)", lblBalanceTotal, SLATE));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        JButton btnOpen = button("Open Plots & Payments →", BLUE);
        JButton btnRefresh = button("↻ Refresh Summary", NAVY);
        btnOpen.addActionListener(e -> cards.show(body, "WORKSPACE"));
        btnRefresh.addActionListener(e -> refreshSummaryAndPlots());
        actions.add(btnOpen);
        actions.add(btnRefresh);

        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(actions, BorderLayout.CENTER);

        home.add(hero, BorderLayout.NORTH);
        home.add(center, BorderLayout.CENTER);
        return home;
    }

    private JPanel statCard(String label, JLabel value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, accent),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel l = new JLabel(label);
        l.setForeground(SLATE);
        value.setForeground(accent);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        p.add(l, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildWorkspacePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JPanel top = new JPanel(new GridLayout(2, 1, 6, 6));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addRow.setOpaque(false);
        addRow.add(new JLabel("Code:")); addRow.add(txtCode);
        addRow.add(new JLabel("Owner:")); addRow.add(txtOwner);
        addRow.add(new JLabel("Location:")); addRow.add(txtLocation);
        addRow.add(new JLabel("Area:")); addRow.add(txtArea);
        addRow.add(new JLabel("Price:")); addRow.add(txtPrice);
        JButton btnAdd = button("＋ Add Plot", BLUE);
        btnAdd.addActionListener(e -> addPlot());
        addRow.add(btnAdd);

        JPanel payRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        payRow.setOpaque(false);
        payRow.add(new JLabel("Amount:")); payRow.add(txtAmount);
        payRow.add(new JLabel("Method:")); payRow.add(cmbMethod);
        payRow.add(new JLabel("Receipt:")); payRow.add(txtReceipt);
        JButton btnPay = button("💳 Record Payment", GREEN);
        btnPay.addActionListener(e -> recordPayment());
        JButton btnHistory = button("🧾 View Installments", SLATE);
        btnHistory.addActionListener(e -> viewInstallments());
        JButton btnDelete = button("🗑 Delete Plot", RED);
        btnDelete.addActionListener(e -> deletePlot());
        JButton btnRefresh = button("↻ Refresh", NAVY);
        btnRefresh.addActionListener(e -> refreshSummaryAndPlots());
        payRow.add(btnPay);
        payRow.add(btnHistory);
        payRow.add(btnDelete);
        payRow.add(btnRefresh);

        top.add(addRow);
        top.add(payRow);

        table.setRowHeight(24);
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        return b;
    }

    private void refreshSummaryAndPlots() {
        model.setRowCount(0);
        String sql = "SELECT id, plot_code, owner_name, location, area_sqm, total_price, amount_paid, status FROM plots ORDER BY id DESC";
        int count = 0;
        BigDecimal totalSum = BigDecimal.ZERO;
        BigDecimal paidSum = BigDecimal.ZERO;
        BigDecimal balSum = BigDecimal.ZERO;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                count++;
                BigDecimal total = rs.getBigDecimal("total_price");
                BigDecimal paid = rs.getBigDecimal("amount_paid");
                BigDecimal bal = total.subtract(paid).max(BigDecimal.ZERO);
                totalSum = totalSum.add(total);
                paidSum = paidSum.add(paid);
                balSum = balSum.add(bal);

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("plot_code"),
                        rs.getString("owner_name"),
                        rs.getString("location"),
                        rs.getDouble("area_sqm"),
                        total,
                        paid,
                        bal,
                        rs.getString("status")
                });
            }
            lblDbStatus.setText("● Connected: umutungo_db");
            lblDbStatus.setForeground(new Color(0x86, 0xEF, 0xAC));
        } catch (Exception ex) {
            lblDbStatus.setText("● DB Offline");
            lblDbStatus.setForeground(new Color(0xFC, 0xA5, 0xA5));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        lblPlotsCount.setText(String.valueOf(count));
        lblTotalValue.setText(nf.format(totalSum));
        lblPaidTotal.setText(nf.format(paidSum));
        lblBalanceTotal.setText(nf.format(balSum));
    }

    private void addPlot() {
        String sql = "INSERT INTO plots (plot_code, owner_name, location, area_sqm, total_price, amount_paid, status) VALUES (?,?,?,?,?,0,'ACTIVE')";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtCode.getText().trim());
            ps.setString(2, txtOwner.getText().trim());
            ps.setString(3, txtLocation.getText().trim());
            ps.setDouble(4, Double.parseDouble(txtArea.getText().trim()));
            ps.setBigDecimal(5, new BigDecimal(txtPrice.getText().trim()));
            ps.executeUpdate();
            txtCode.setText(""); txtOwner.setText(""); txtLocation.setText(""); txtArea.setText(""); txtPrice.setText("");
            refreshSummaryAndPlots();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewInstallments() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a plot row first.");
            return;
        }
        int plotId = (int) model.getValueAt(row, 0);
        String plotCode = String.valueOf(model.getValueAt(row, 1));
        String owner = String.valueOf(model.getValueAt(row, 2));

        DefaultTableModel histModel = new DefaultTableModel(
                new String[]{"ID", "Amount (RWF)", "Date", "Method", "Receipt"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        BigDecimal sum = BigDecimal.ZERO;
        String sql = "SELECT id, amount, payment_date, payment_method, receipt_ref FROM installments WHERE plot_id = ? ORDER BY id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, plotId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal amt = rs.getBigDecimal("amount");
                    sum = sum.add(amt);
                    histModel.addRow(new Object[]{
                            rs.getInt("id"),
                            amt,
                            rs.getDate("payment_date"),
                            rs.getString("payment_method"),
                            rs.getString("receipt_ref")
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTable histTable = new JTable(histModel);
        histTable.setRowHeight(22);
        histTable.getTableHeader().setBackground(NAVY);
        histTable.getTableHeader().setForeground(Color.WHITE);

        JPanel dialogPanel = new JPanel(new BorderLayout(8, 8));
        dialogPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        dialogPanel.add(new JScrollPane(histTable), BorderLayout.CENTER);

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        JLabel totalLbl = new JLabel("Total Recorded Installments: " + nf.format(sum) + " RWF");
        totalLbl.setFont(totalLbl.getFont().deriveFont(Font.BOLD, 13f));
        dialogPanel.add(totalLbl, BorderLayout.SOUTH);

        dialogPanel.setPreferredSize(new Dimension(620, 280));
        JOptionPane.showMessageDialog(this, dialogPanel, "Installments — " + plotCode + " (" + owner + ")", JOptionPane.PLAIN_MESSAGE);
    }

    private void deletePlot() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a plot row first.");
            return;
        }
        int plotId = (int) model.getValueAt(row, 0);
        String plotCode = String.valueOf(model.getValueAt(row, 1));
        String owner = String.valueOf(model.getValueAt(row, 2));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete plot " + plotCode + " (" + owner + ") and its installment history?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM installments WHERE plot_id = ?")) {
                    ps.setInt(1, plotId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM plots WHERE id = ?")) {
                    ps.setInt(1, plotId);
                    int deleted = ps.executeUpdate();
                    if (deleted == 0) {
                        throw new SQLException("Plot was not found in database.");
                    }
                }
                c.commit();
                refreshSummaryAndPlots();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recordPayment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a plot row first.");
            return;
        }
        int plotId = (int) model.getValueAt(row, 0);
        BigDecimal amt = new BigDecimal(txtAmount.getText().trim());

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO installments (plot_id, amount, payment_date, payment_method, receipt_ref) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, plotId);
                    ps.setBigDecimal(2, amt);
                    ps.setDate(3, Date.valueOf(LocalDate.now()));
                    ps.setString(4, (String) cmbMethod.getSelectedItem());
                    ps.setString(5, txtReceipt.getText().trim());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE plots SET amount_paid = amount_paid + ?, status = CASE WHEN amount_paid + ? >= total_price THEN 'COMPLETED' ELSE 'ACTIVE' END WHERE id = ?")) {
                    ps.setBigDecimal(1, amt);
                    ps.setBigDecimal(2, amt);
                    ps.setInt(3, plotId);
                    ps.executeUpdate();
                }
                c.commit();
                txtAmount.setText(""); txtReceipt.setText("");
                refreshSummaryAndPlots();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new UmutungoLandTrackerApp().setVisible(true);
        });
    }
}
