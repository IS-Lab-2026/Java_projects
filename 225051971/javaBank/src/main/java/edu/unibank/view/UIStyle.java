package edu.unibank.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Shared visual constants and lightweight Swing styling helpers (pure javax.swing).
 */
public final class UIStyle {

    public static final Color NAVY = new Color(27, 54, 93);
    public static final Color TEAL = new Color(14, 124, 102);
    public static final Color BG_LIGHT = new Color(244, 247, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color CARD_BORDER = new Color(216, 224, 234);
    public static final Color TEXT_DARK = new Color(31, 41, 55);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color SOFT_TEAL_BG = new Color(235, 248, 245);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color WARNING = new Color(180, 83, 9);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 26);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 17);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font BALANCE_FONT = new Font("SansSerif", Font.BOLD, 40);

    private UIStyle() {
    }

    public static String formatCurrency(BigDecimal amount) {
        DecimalFormat formatter = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
        return "RWF " + formatter.format(amount.setScale(0, RoundingMode.HALF_UP));
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BOLD_FONT);
        btn.setBackground(NAVY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        return btn;
    }

    public static JButton accentButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(TEAL);
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BOLD_FONT);
        btn.setBackground(Color.WHITE);
        btn.setForeground(NAVY);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 1),
                BorderFactory.createEmptyBorder(11, 20, 11, 20)
        ));
        return btn;
    }

    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        );
        panel.setBorder(border);
        return panel;
    }

    public static JLabel mutedLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(BODY_FONT);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }
}
