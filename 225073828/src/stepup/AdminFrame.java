package stepup;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

/** Administrator window. Each tab is in its own file to keep the code short. */
public class AdminFrame extends JFrame {

    /** A tab that can read its data again from the database. */
    interface Refreshable {
        void load();
    }

    public AdminFrame(String name) {
        super("Step Up Media - Administrator");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Videos", new VideosPanel());
        tabs.addTab("Video prices", new PricesPanel());
        tabs.addTab("Employees", new EmployeesPanel());
        tabs.addTab("Salaries", new SalariesPanel());
        tabs.addTab("Payments", new PaymentsPanel());
        tabs.addTab("Reports", new ReportPanel());

        // When a tab is opened, show the newest data.
        tabs.addChangeListener(e -> ((Refreshable) tabs.getSelectedComponent()).load());
        ((Refreshable) tabs.getSelectedComponent()).load();

        add(Ui.header(this, "Administrator: " + name), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1020, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    /** Puts a table in the middle and the buttons under it. */
    static void arrange(JPanel panel, JTable table, JComponent... bottom) {
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JComponent c : bottom) {
            row.add(c);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(row, BorderLayout.SOUTH);
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }
}
