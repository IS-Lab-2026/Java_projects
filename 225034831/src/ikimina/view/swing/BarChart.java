package ikimina.view.swing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;
import java.util.ArrayList;
import java.util.List;

/** VIEW: a small bar chart drawn with Java2D (one or more series, no extra libraries). */
public class BarChart extends JComponent {
    private static final Color[] COLORS = {new Color(0x1F, 0x7A, 0xD0), new Color(0x2E, 0xB8, 0x6B), new Color(0xF0, 0x8A, 0x1B)};
    private static final Color GRID = new Color(0xDD, 0xE1, 0xE8);
    private static final Color TEXT = new Color(0x33, 0x3B, 0x4A);

    private String title = "";
    private String emptyText = "";
    private List<String> labels = new ArrayList<>();
    private List<String> seriesNames = new ArrayList<>();
    private List<double[]> series = new ArrayList<>();

    /** Clickable area of one bar, rebuilt on every paint. */
    private static final class Hit { Rectangle r; int series, index; String tip; }
    private final List<Hit> hits = new ArrayList<>();
    private Hit hover;
    private BiConsumer<Integer, Integer> onBarClick;

    /** Called with (series, index) when the user clicks a bar. */
    public void setOnBarClick(BiConsumer<Integer, Integer> handler) { this.onBarClick = handler; }

    private Hit hitAt(Point p) {
        for (Hit h : hits) if (h.r.contains(p)) return h;
        return null;
    }

    public BarChart() {
        addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Hit h = hitAt(e.getPoint());
                if (h != hover) {
                    hover = h;
                    setCursor(Cursor.getPredefinedCursor(h != null && onBarClick != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    setToolTipText(h == null ? null : h.tip);
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                Hit h = hitAt(e.getPoint());
                if (h != null && onBarClick != null) onBarClick.accept(h.series, h.index);
            }
            @Override public void mouseExited(MouseEvent e) { hover = null; repaint(); }
        });
        ToolTipManager.sharedInstance().registerComponent(this);
        setPreferredSize(new Dimension(280, 260));
        setOpaque(true);
        setBackground(Color.WHITE);
    }

    public void setData(String title, List<String> labels, List<String> seriesNames, List<double[]> series, String emptyText) {
        this.title = title;
        this.labels = labels;
        this.seriesNames = seriesNames;
        this.series = series;
        this.emptyText = emptyText;
        repaint();
    }

    static String compact(double v) {
        if (v >= 1_000_000) return String.format("%.1fM", v / 1_000_000);
        if (v >= 1_000) return String.format("%.1fk", v / 1_000).replace(".0k", "k");
        return String.format("%.0f", v);
    }

    /** Smallest "round" step (1, 2, 5 times a power of ten) so that four steps cover the largest value. */
    static double niceStep(double max) {
        if (max <= 0) return 1;
        double raw = max / 4;
        double pow = Math.pow(10, Math.floor(Math.log10(raw)));
        for (double m : new double[]{1, 2, 5, 10}) if (m * pow >= raw) return m * pow;
        return 10 * pow;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        hits.clear();
        int w = getWidth(), h = getHeight();
        g2.setColor(getBackground());
        g2.fillRect(0, 0, w, h);
        g2.setColor(GRID);
        g2.drawRect(0, 0, w - 1, h - 1);

        Font base = getFont();
        g2.setColor(TEXT);
        g2.setFont(base.deriveFont(Font.BOLD, 13f));
        g2.drawString(title, 10, 20);

        // legend
        int top = 34;
        if (series.size() > 1) {
            g2.setFont(base.deriveFont(11f));
            int x = 10;
            for (int s = 0; s < series.size(); s++) {
                g2.setColor(COLORS[s % COLORS.length]);
                g2.fillRect(x, 31, 10, 10);
                g2.setColor(TEXT);
                g2.drawString(seriesNames.get(s), x + 14, 40);
                x += 14 + g2.getFontMetrics().stringWidth(seriesNames.get(s)) + 14;
            }
            top = 50;
        }

        double max = 0;
        for (double[] arr : series) for (double v : arr) max = Math.max(max, v);
        if (labels.isEmpty() || max <= 0) {
            g2.setColor(new Color(0x8A, 0x93, 0xA3));
            g2.setFont(base.deriveFont(12f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyText, (w - fm.stringWidth(emptyText)) / 2, (h + top) / 2);
            g2.dispose();
            return;
        }

        int left = 50, right = 12, bottom = 30;
        int plotW = w - left - right, plotH = h - top - bottom, plotBottom = top + plotH;
        double step = niceStep(max), scaleMax = step * 4;

        g2.setFont(base.deriveFont(10f));
        FontMetrics fm = g2.getFontMetrics();
        for (int k = 0; k <= 4; k++) {
            int y = plotBottom - (int) Math.round(k * plotH / 4.0);
            g2.setColor(GRID);
            g2.drawLine(left, y, left + plotW, y);
            g2.setColor(TEXT);
            String t = compact(k * step);
            g2.drawString(t, left - 6 - fm.stringWidth(t), y + 4);
        }

        int n = labels.size();
        double groupW = plotW / (double) n;
        int barW = Math.max(3, (int) (groupW * 0.7 / series.size()));
        for (int i = 0; i < n; i++) {
            double groupX = left + i * groupW + (groupW - barW * series.size()) / 2;
            for (int s = 0; s < series.size(); s++) {
                double v = series.get(s)[i];
                int barH = (int) Math.round(v / scaleMax * plotH);
                int x = (int) Math.round(groupX + s * barW);
                Color col = COLORS[s % COLORS.length];
                Hit hit = new Hit();
                hit.r = new Rectangle(x, plotBottom - Math.max(barH, 4), barW - 1, Math.max(barH, 4));
                hit.series = s; hit.index = i;
                hit.tip = labels.get(i) + " - " + seriesNames.get(s % seriesNames.size()) + ": " + String.format("%,.0f", v);
                hits.add(hit);
                boolean on = hover != null && hover.series == s && hover.index == i;
                g2.setPaint(new GradientPaint(x, plotBottom - barH, on ? col.brighter() : col, x, plotBottom, on ? col : col.darker()));
                g2.fillRoundRect(x, plotBottom - barH, barW - 1, barH, 4, 4);
                if (on) { g2.setColor(TEXT); g2.drawRoundRect(x, plotBottom - barH, barW - 2, barH - 1, 4, 4); }
                if (v > 0 && n <= 6) {
                    String t = compact(v);
                    g2.setColor(TEXT);
                    g2.drawString(t, x + (barW - fm.stringWidth(t)) / 2, plotBottom - barH - 3);
                }
            }
            String label = labels.get(i);
            while (label.length() > 1 && fm.stringWidth(label) > groupW - 2) label = label.substring(0, label.length() - 1);
            g2.setColor(TEXT);
            g2.drawString(label, (int) (left + i * groupW + (groupW - fm.stringWidth(label)) / 2), plotBottom + 16);
        }
        g2.dispose();
    }
}
