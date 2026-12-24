package rw.imizi.view;

import java.awt.*;
import javax.swing.*;

public class Theme {
    public static final Color GREEN = new Color(31, 107, 58);

    public static void apply() {
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); }
        catch (Exception e) { System.out.println("Using the default look."); }
        UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("SansSerif", Font.PLAIN, 15));
    }

    /** The logo: a tomato with a leaf on a white circle, drawn in code. */
    public static java.awt.image.BufferedImage logo(int size) {
        var img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(size / 64.0, size / 64.0);
        g.setColor(Color.WHITE);
        g.fillOval(0, 0, 64, 64);
        g.setColor(new Color(214, 64, 45));
        g.fillOval(14, 21, 36, 33);
        g.setColor(new Color(86, 160, 60));
        var leaf = new java.awt.geom.Path2D.Double();
        leaf.moveTo(32, 25);
        leaf.quadTo(34, 6, 51, 9);
        leaf.quadTo(49, 24, 32, 25);
        g.fill(leaf);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(32, 25, 27, 15);
        g.dispose();
        return img;
    }

    public static JLabel header(String text) {
        var h = new JLabel(text);
        h.setOpaque(true);
        h.setIcon(new ImageIcon(logo(48)));
        h.setIconTextGap(12);
        h.setBackground(GREEN);
        h.setForeground(Color.WHITE);
        h.setFont(new Font("SansSerif", Font.BOLD, 20));
        h.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return h;
    }
}
