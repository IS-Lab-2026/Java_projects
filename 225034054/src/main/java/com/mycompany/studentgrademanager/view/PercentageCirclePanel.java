package com.mycompany.studentgrademanager.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class PercentageCirclePanel extends JPanel {

    private double percentage;
    private String subtitle = "Overall";

    public PercentageCirclePanel(double percentage) {
        this.percentage = clamp(percentage);
        setOpaque(false);
    }

    public void setPercentage(double percentage) {
        this.percentage = clamp(percentage);
        repaint();
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle != null ? subtitle : "Overall";
        repaint();
    }

    private double clamp(double value) {
        if (value < 0) return 0;
        if (value > 100) return 100;
        return value;
    }

    private Color getSoftProgressColor() {
        if (percentage >= 75) return new Color(52, 168, 120); // Soft mint green
        if (percentage >= 50) return new Color(217, 155, 56); // Soft warm amber
        return new Color(214, 92, 92); // Soft coral red
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int strokeWidth = 12;
        int diameter = Math.min(getWidth(), getHeight()) - strokeWidth - 10;
        if (diameter <= 20) {
            g2.dispose();
            return;
        }

        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(229, 233, 240));
        g2.drawOval(x, y, diameter, diameter);

        int angleExtent = (int) Math.round(-(percentage / 100.0) * 360.0);
        g2.setColor(getSoftProgressColor());
        g2.drawArc(x, y, diameter, diameter, 90, angleExtent);

        // If 0%, show "-" instead of "0.0%"
        String pctText = percentage == 0.0 ? "-" : String.format("%.1f%%", percentage);
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.setColor(new Color(30, 41, 59));
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(pctText)) / 2;
        int textY = (getHeight() / 2) - 2;
        g2.drawString(pctText, textX, textY);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(100, 116, 139));
        FontMetrics subFm = g2.getFontMetrics();
        String sub = percentage == 0.0 ? "No marks yet" : subtitle;
        int subX = (getWidth() - subFm.stringWidth(sub)) / 2;
        int subY = (getHeight() / 2) + 16;
        g2.drawString(sub, subX, subY);

        g2.dispose();
    }
}