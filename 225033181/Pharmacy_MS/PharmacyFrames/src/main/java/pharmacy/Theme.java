package pharmacy;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.LayoutManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** The colors and small helpers used by the screens, the same colors as the original forms. */
final class Theme {
    static final Color BACKGROUND = new Color(235, 241, 243);
    static final Color GREEN_PANEL = new Color(204, 255, 204);
    static final Color PINK_PANEL = new Color(255, 204, 204);
    static final Color TITLE = new Color(8, 76, 73);
    static final Color TEAL = new Color(0, 107, 96);
    static final Color RED = new Color(255, 102, 102);

    private Theme() {}

    static JLabel title(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Dialog", Font.BOLD, size));
        label.setForeground(TITLE);
        return label;
    }

    /** Teal button with white text (Add to stock, Record Sales...). */
    static JButton primary(String text) {
        JButton button = new JButton(text);
        button.setBackground(TEAL);
        button.setForeground(Color.WHITE);
        return button;
    }

    /** Red button (Back, Refresh, Logout, Delete). */
    static JButton danger(String text) {
        JButton button = new JButton(text);
        button.setBackground(RED);
        return button;
    }

    /** Light pink button (Exit). */
    static JButton soft(String text) {
        JButton button = new JButton(text);
        button.setBackground(PINK_PANEL);
        return button;
    }

    /** Page title on the left, buttons on the right. */
    static JPanel header(String title, JButton... buttons) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(title(title, 24), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        for (JButton button : buttons) right.add(button);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    /** Maximum width of the data screens (tables, forms) when the window is maximized. */
    static final int WIDE = 1100;

    /**
     * Lays out one child in the middle of the window so it does not stretch across a big screen.
     * fillHeight=false: the child keeps its normal size (menus, login).
     * fillHeight=true: the child fills the height and is at most maxWidth wide (tables, forms).
     */
    private static final class CenterLayout implements LayoutManager {
        private final int maxWidth;
        private final boolean fillHeight;

        CenterLayout(int maxWidth, boolean fillHeight) {
            this.maxWidth = maxWidth;
            this.fillHeight = fillHeight;
        }

        @Override public void addLayoutComponent(String name, Component comp) {}
        @Override public void removeLayoutComponent(Component comp) {}

        @Override public Dimension preferredLayoutSize(Container parent) {
            return parent.getComponentCount() == 0 ? new Dimension() : parent.getComponent(0).getPreferredSize();
        }

        @Override public Dimension minimumLayoutSize(Container parent) {
            return parent.getComponentCount() == 0 ? new Dimension() : parent.getComponent(0).getMinimumSize();
        }

        @Override public void layoutContainer(Container parent) {
            if (parent.getComponentCount() == 0) return;
            Component child = parent.getComponent(0);
            Dimension pref = child.getPreferredSize();
            int width = fillHeight
                    ? Math.min(parent.getWidth(), Math.max(maxWidth, pref.width))
                    : Math.min(parent.getWidth(), pref.width);
            int height = fillHeight ? parent.getHeight() : Math.min(parent.getHeight(), pref.height);
            child.setBounds((parent.getWidth() - width) / 2, (parent.getHeight() - height) / 2, width, height);
        }
    }

    private static JPanel centeredHolder(Component child, int maxWidth, boolean fillHeight) {
        JPanel holder = new JPanel(new CenterLayout(maxWidth, fillHeight));
        holder.setBackground(BACKGROUND);
        holder.add(child);
        return holder;
    }

    /** Menu and login screens: a compact page kept in the middle of the window. */
    static JPanel content(JFrame frame) {
        JPanel page = new JPanel(new BorderLayout(0, 9));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(12, 12, 12, 12));
        frame.setContentPane(centeredHolder(page, 0, false));
        return page;
    }

    /** Table screens: the page grows with the window but never gets wider than WIDE. */
    static JPanel wideContent(JFrame frame) {
        JPanel page = new JPanel(new BorderLayout(0, 9));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(12, 12, 12, 12));
        frame.setContentPane(centeredHolder(page, WIDE, true));
        return page;
    }

    /** For the NetBeans-designed screens: keeps their layout but centers it with a maximum width. */
    static void centerExisting(JFrame frame) {
        Container old = frame.getContentPane();
        old.setBackground(BACKGROUND);
        frame.setContentPane(centeredHolder(old, WIDE, true));
    }

    /** The big colored panel that holds the tables and forms. */
    static JPanel panel(Color color) {
        JPanel panel = new JPanel(new BorderLayout(0, 9));
        panel.setBackground(color);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        return panel;
    }
}
