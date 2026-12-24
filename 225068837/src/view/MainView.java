 package rw.imizi.view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainView extends JFrame {
    public final JTabbedPane tabs = new JTabbedPane();
    public final JButton signOut = new JButton("Sign out");

    public MainView(String title) {
        super(title);

        // ===== TOP GREEN HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.add(Theme.header(title), BorderLayout.CENTER);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        topRight.setOpaque(false);
        topRight.add(signOut);
        header.add(topRight, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ===== CENTER TABS =====
        add(tabs, BorderLayout.CENTER);

        // ===== FOOTER (RSE-style, compact) =====
        add(buildFooter(), BorderLayout.SOUTH);

        setIconImage(Theme.logo(64));
        setSize(1100, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel buildFooter() {
        Color blue = new Color(52, 152, 219);
        Color blueDark = new Color(41, 128, 185);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(blue);

        JPanel columns = new JPanel(new GridLayout(1, 4, 16, 0));
        columns.setBackground(blue);
        columns.setBorder(BorderFactory.createEmptyBorder(10, 24, 8, 24));

        columns.add(brandColumn(blue));
        columns.add(linkColumn(blue, "Company", new String[]{
                "About us", "Board of directors", "Management",
                "Public education", "Book an appointment", "Public holidays"
        }));
        columns.add(linkColumn(blue, "Quick links", new String[]{
                "News", "Listed products", "Vendors", "Customers",
                "Delivery areas", "FAQs"
        }));
        columns.add(contactColumn(blue));

        footer.add(columns, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(blueDark);
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 24, 5, 24));

        JPanel leftLinks = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        leftLinks.setOpaque(false);
        for (String txt : new String[]{"Terms & Conditions", "Privacy Policy"}) {
            JLabel l = new JLabel(txt);
            l.setForeground(Color.WHITE);
            l.setFont(new Font("SansSerif", Font.PLAIN, 11));
            leftLinks.add(l);
        }

        JLabel copyright = new JLabel("© 2026 Imizi Fresh. All rights Reserved.");
        copyright.setForeground(Color.WHITE);
        copyright.setFont(new Font("SansSerif", Font.PLAIN, 11));

        bottom.add(leftLinks, BorderLayout.WEST);
        bottom.add(copyright, BorderLayout.EAST);
        footer.add(bottom, BorderLayout.SOUTH);

        return footer;
    }

    private JPanel brandColumn(Color bg) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(bg);

        JLabel logo = new JLabel(new ImageIcon(Theme.logo(32)));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(logo);
        p.add(Box.createVerticalStrut(4));

        for (String line : new String[]{
                "Imizi Fresh", "1st Floor, KCT, KK 15", "PO BOX 5337 Kigali, Rwanda"
        }) {
            JLabel l = new JLabel(line);
            l.setForeground(Color.WHITE);
            l.setFont(new Font("SansSerif", Font.PLAIN, 11));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
            p.add(Box.createVerticalStrut(2));
        }
        return p;
    }

    private JPanel linkColumn(Color bg, String heading, String[] items) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(bg);

        JLabel title = new JLabel(heading);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(6));

        for (String item : items) {
            JLabel l = new JLabel(item);
            l.setForeground(new Color(235, 245, 255));
            l.setFont(new Font("SansSerif", Font.PLAIN, 11));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
            p.add(Box.createVerticalStrut(3));
        }
        return p;
    }

    private JPanel contactColumn(Color bg) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(bg);

        JLabel title = new JLabel("Contact us");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(6));

        for (String line : new String[]{
                "Tel: +250 788 123 456", "Toll free: 5337", "Email: info@imizi.rw"
        }) {
            JLabel l = new JLabel(line);
            l.setForeground(new Color(235, 245, 255));
            l.setFont(new Font("SansSerif", Font.PLAIN, 11));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
            p.add(Box.createVerticalStrut(3));
        }

        JPanel social = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        social.setOpaque(false);
        social.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String s : new String[]{"FB", "YT", "X", "IG"}) {
            JButton b = new JButton(s);
            b.setPreferredSize(new Dimension(36, 24));
            b.setMargin(new Insets(0, 0, 0, 0));
            b.setFocusPainted(false);
            b.setBackground(Color.WHITE);
            b.setForeground(new Color(41, 128, 185));
            b.setFont(new Font("SansSerif", Font.BOLD, 10));
            b.setBorderPainted(false);
            social.add(b);
        }
        p.add(Box.createVerticalStrut(4));
        p.add(social);
        return p;
    }

    public static JTable table(String... columns) {
        var t = new JTable(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        t.setRowHeight(30);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    public static void fill(JTable t, List<Object[]> rows) {
        var m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        rows.forEach(m::addRow);
    }

    public void addTab(String title, JTable table, JComponent... controls) {
        var bar = new JPanel(new GridLayout(0, 1));
        JPanel row = null;
        for (int i = 0; i < controls.length; i++) {
            if (i % 6 == 0) bar.add(row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6)));
            row.add(controls[i]);
        }
        var panel = new JPanel(new BorderLayout());
        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table));
        tabs.addTab(title, panel);
    }
}