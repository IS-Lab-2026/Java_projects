package com.mycompany.swms;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared look of the SWMS application: colours, drawn icons, rounded buttons,
 * cards, text fields and tables. The screens themselves are laid out in the
 * NetBeans Form Editor (.form files); this class only adds what the Form
 * Editor cannot set (rounded buttons, icons, borders, table renderers).
 */
public final class Theme {

    private Theme() { }

    // ---- Colours ----
    public static final Color SIDE      = new Color(15, 61, 54);    // sidebar
    public static final Color SIDE_ON   = new Color(27, 90, 78);    // active menu item
    public static final Color SIDE_HV   = new Color(22, 76, 67);    // menu hover
    public static final Color MINT      = new Color(47, 191, 143);  // accent
    public static final Color SIDE_TXT  = new Color(207, 230, 222);
    public static final Color PRIMARY   = new Color(18, 128, 95);   // main buttons
    public static final Color PRIMARY_HV= new Color(14, 106, 79);
    public static final Color DANGER    = new Color(198, 40, 40);
    public static final Color DANGER_HV = new Color(168, 30, 30);
    public static final Color PAGE      = new Color(243, 246, 245);
    public static final Color BORDER    = new Color(223, 232, 229);
    public static final Color FIELD_BD  = new Color(205, 219, 214);
    public static final Color TEXT      = new Color(28, 43, 39);
    public static final Color MUTED     = new Color(93, 111, 105);
    public static final Color TH_BG     = new Color(238, 244, 242);
    public static final Color CHIP_BD   = new Color(205, 219, 214);

    public static Font font(int style, int size) { return new Font("Segoe UI", style, size); }

    // ---------------------------------------------------------------- icons
    public static final int HOME = 0, PLUS = 1, LIST = 2, TRUCK = 3, LOGOUT = 4, CHECK = 5, RECYCLE = 6;

    private static class DrawnIcon implements Icon {
        private final int kind, size; private final Color fg, tint; private final boolean round;
        DrawnIcon(int kind, int size, Color fg, Color tint, boolean round) {
            this.kind = kind; this.size = size; this.fg = fg; this.tint = tint; this.round = round;
        }
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            double glyph = tint == null ? size : size * 0.5;
            if (tint != null) {
                g.setColor(tint);
                if (round) g.fill(new RoundRectangle2D.Double(0, 0, size, size, size * 0.3, size * 0.3));
                else g.fillOval(0, 0, size, size);
                g.translate((size - glyph) / 2, (size - glyph) / 2);
            }
            double s = glyph / 24.0;
            g.scale(s, s);
            g.setColor(fg);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case HOME: {
                    Path2D p = new Path2D.Double(); p.moveTo(3, 11); p.lineTo(12, 3); p.lineTo(21, 11); g.draw(p);
                    Path2D b = new Path2D.Double(); b.moveTo(5, 10); b.lineTo(5, 20); b.lineTo(19, 20); b.lineTo(19, 10); g.draw(b);
                    break;
                }
                case PLUS:
                    g.drawLine(12, 5, 12, 19); g.drawLine(5, 12, 19, 12);
                    break;
                case LIST:
                    g.drawLine(8, 6, 21, 6); g.drawLine(8, 12, 21, 12); g.drawLine(8, 18, 21, 18);
                    g.drawLine(3, 6, 3, 6); g.drawLine(3, 12, 3, 12); g.drawLine(3, 18, 3, 18);
                    break;
                case TRUCK: {
                    g.drawRect(2, 6, 12, 10);
                    Path2D p = new Path2D.Double(); p.moveTo(14, 10); p.lineTo(18, 10); p.lineTo(21, 13); p.lineTo(21, 16); p.lineTo(14, 16); g.draw(p);
                    g.drawOval(4, 17, 4, 4); g.drawOval(15, 17, 4, 4);
                    break;
                }
                case LOGOUT: {
                    Path2D p = new Path2D.Double(); p.moveTo(9, 21); p.lineTo(5, 21); p.lineTo(5, 3); p.lineTo(9, 3); g.draw(p);
                    g.drawLine(10, 12, 21, 12); g.drawLine(17, 8, 21, 12); g.drawLine(17, 16, 21, 12);
                    break;
                }
                case CHECK: {
                    Path2D p = new Path2D.Double(); p.moveTo(5, 12.5); p.lineTo(10, 17.5); p.lineTo(19, 7); g.draw(p);
                    break;
                }
                case RECYCLE: {
                    g.draw(new Arc2D.Double(3, 3, 18, 18, 40, 280, Arc2D.OPEN));
                    Path2D h = new Path2D.Double(); h.moveTo(15.5, 2.5); h.lineTo(19.5, 5.5); h.lineTo(15, 8.5); g.draw(h);
                    break;
                }
                default:
                    break;
            }
            g.dispose();
        }
    }

    /** Plain line icon (menu buttons). */
    public static Icon icon(int kind, int size, Color color) { return new DrawnIcon(kind, size, color, null, false); }
    /** Icon on a tinted rounded square or circle (statistic cards, logo). */
    public static Icon badge(int kind, int size, Color glyph, Color tint, boolean round) { return new DrawnIcon(kind, size, glyph, tint, round); }

    /** Loads a picture from the project resources or the project folder (null if not found). */
    public static ImageIcon picture(String name, int w, int h) {
        try {
            java.awt.image.BufferedImage img = null;
            try (InputStream in = Theme.class.getResourceAsStream("/" + name)) {
                if (in != null) img = ImageIO.read(in);
            }
            if (img == null) {
                for (String p : new String[]{name, "src/main/resources/" + name}) {
                    File f = new File(p);
                    if (f.exists()) { img = ImageIO.read(f); break; }
                }
            }
            if (img == null) return null;
            double s = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
            int iw = (int) Math.round(img.getWidth() * s), ih = (int) Math.round(img.getHeight() * s);
            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setClip(new RoundRectangle2D.Double(0, 0, w, h, 24, 24));
            g.drawImage(img, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            g.dispose();
            return new ImageIcon(out);
        } catch (Exception e) {
            return null;
        }
    }

    // -------------------------------------------------------------- buttons
    private static final String BASE = "swms.base", HOVER = "swms.hover", OUTLINE = "swms.outline", BAR = "swms.bar";

    private static class RoundButtonUI extends BasicButtonUI {
        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = c.getWidth(), h = c.getHeight();
            Color bg = c.getBackground();
            if (bg != null && bg.getAlpha() > 0) {
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
            }
            Color bar = (Color) c.getClientProperty(BAR);
            if (bar != null) { g2.setColor(bar); g2.fill(new RoundRectangle2D.Double(0, 6, 4, h - 12, 4, 4)); }
            Color ol = (Color) c.getClientProperty(OUTLINE);
            if (ol != null) { g2.setColor(ol); g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 12, 12)); }
            g2.dispose();
            super.paint(g, c);
        }
    }

    private static class HoverListener extends MouseAdapter {
        @Override public void mouseEntered(MouseEvent e) {
            JComponent c = (JComponent) e.getComponent(); Color h = (Color) c.getClientProperty(HOVER);
            if (h != null) c.setBackground(h);
        }
        @Override public void mouseExited(MouseEvent e) {
            JComponent c = (JComponent) e.getComponent(); Color b = (Color) c.getClientProperty(BASE);
            if (b != null) c.setBackground(b);
        }
    }

    public static void button(JButton b, Color bg, Color fg, Color hover, Color outline, int fontSize) {
        b.setUI(new RoundButtonUI());
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setFont(font(Font.BOLD, fontSize));
        b.setForeground(fg); b.setBackground(bg);
        b.putClientProperty(BASE, bg); b.putClientProperty(HOVER, hover); b.putClientProperty(OUTLINE, outline);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        for (MouseListener l : b.getMouseListeners()) if (l instanceof HoverListener) b.removeMouseListener(l);
        b.addMouseListener(new HoverListener());
    }

    public static void primaryButton(JButton b, int size) { button(b, PRIMARY, Color.WHITE, PRIMARY_HV, null, size); }
    public static void dangerButton(JButton b, int size) { button(b, DANGER, Color.WHITE, DANGER_HV, null, size); }
    public static void outlineButton(JButton b, int size) { button(b, Color.WHITE, PRIMARY, new Color(236, 246, 242), new Color(188, 214, 205), size); }
    /** Text-only link style (e.g. "Sign up"). */
    public static void linkButton(JButton b, int size) {
        button(b, new Color(0, 0, 0, 0), PRIMARY, new Color(0, 0, 0, 0), null, size);
        b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    }
    /** Filter chip / tag: filled when selected. */
    public static void chip(JButton b, boolean on) {
        if (on) button(b, PRIMARY, Color.WHITE, PRIMARY_HV, null, 13);
        else button(b, Color.WHITE, MUTED, new Color(236, 246, 242), CHIP_BD, 13);
        b.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
    }

    // -------------------------------------------------------------- sidebar
    /** Styles the sidebar. nav = Home, Report, My Reports, Collection; active = index of current page (-1 none). */
    public static void sidebar(JButton[] nav, JButton logout, JLabel logo, int active) {
        int[] kinds = {HOME, PLUS, LIST, TRUCK};
        for (int i = 0; i < nav.length; i++) {
            boolean on = (i == active);
            button(nav[i], on ? SIDE_ON : SIDE, on ? Color.WHITE : SIDE_TXT, on ? SIDE_ON : SIDE_HV, null, 14);
            nav[i].setHorizontalAlignment(SwingConstants.LEFT);
            nav[i].setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 8));
            nav[i].setIconTextGap(12);
            nav[i].setIcon(icon(kinds[i], 20, on ? Color.WHITE : SIDE_TXT));
            nav[i].putClientProperty(BAR, on ? MINT : null);
        }
        button(logout, SIDE, SIDE_TXT, DANGER_HV, null, 14);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 8));
        logout.setIconTextGap(12);
        logout.setIcon(icon(LOGOUT, 20, SIDE_TXT));
        logout.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { logout.setForeground(Color.WHITE); }
            @Override public void mouseExited(MouseEvent e) { logout.setForeground(SIDE_TXT); }
        });
        logo.setText("");
        logo.setIcon(badge(RECYCLE, 38, SIDE, MINT, true));
    }

    // ---------------------------------------------------------------- cards
    /** Adds the thin card outline on top of the padding that the form already set. */
    public static void card(JComponent c) {
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1), c.getBorder()));
    }

    public static void field(javax.swing.text.JTextComponent f) {
        f.setCaretColor(PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(FIELD_BD, 1),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));
    }

    // --------------------------------------------------------------- tables
    private static class Pill extends JLabel {
        private Color bg = Color.WHITE;
        Pill() { setOpaque(false); setHorizontalAlignment(SwingConstants.LEFT); }
        void set(String text) {
            setText(text == null ? "" : text);
            String t = getText().toLowerCase();
            if (t.contains("pend")) { bg = new Color(255, 241, 214); setForeground(new Color(138, 90, 0)); }
            else if (t.contains("collect") || t.contains("complet") || t.contains("done")) { bg = new Color(217, 243, 232); setForeground(new Color(11, 107, 76)); }
            else if (t.contains("sched") || t.contains("progress")) { bg = new Color(220, 235, 251); setForeground(new Color(23, 89, 143)); }
            else { bg = new Color(0, 0, 0, 0); setForeground(TEXT); }
            setFont(font(Font.BOLD, 12));
        }
        @Override protected void paintComponent(Graphics g) {
            if (!getText().isEmpty() && bg.getAlpha() > 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                FontMetrics fm = g2.getFontMetrics(getFont());
                int w = fm.stringWidth(getText()) + 20, h = 22;
                g2.setColor(bg); g2.fillRoundRect(10, (getHeight() - h) / 2, w, h, h, h);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    public static void table(JTable t, JScrollPane sp) {
        t.setFont(font(Font.PLAIN, 13));
        t.setForeground(TEXT);
        t.setRowHeight(40);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(237, 242, 240));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(226, 242, 235));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 38));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
                setOpaque(true); setBackground(TH_BG); setForeground(new Color(65, 86, 79));
                setFont(font(Font.BOLD, 12));
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Pill pill = new Pill();
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                String col = tb.getColumnName(c);
                if ("Status".equalsIgnoreCase(col)) {
                    pill.set(v == null ? "" : v.toString());
                    pill.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
                    return pill;
                }
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!sel) { setBackground(Color.WHITE); setForeground(TEXT); }
                return this;
            }
        });
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
    }
}
