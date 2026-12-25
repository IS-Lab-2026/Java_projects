package stepup;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Admin tab: a simple report for one month, which can be saved as a text file. */
public class ReportPanel extends JPanel implements AdminFrame.Refreshable {

    private final JTextField month = new JTextField(YearMonth.now().toString(), 8);
    private final JTextArea text = new JTextArea();

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        text.setEditable(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Month (YYYY-MM)"));
        row.add(month);
        row.add(AdminFrame.button("Generate report", this::load));
        row.add(AdminFrame.button("Save as text file", this::save));
        add(new JScrollPane(text), BorderLayout.CENTER);
        add(row, BorderLayout.SOUTH);
    }

    @Override
    public void load() {
        String m = Ui.readMonth(this, month.getText());
        if (m == null) {
            return;
        }
        try {
            StringBuilder r = new StringBuilder();
            r.append("STEP UP MEDIA - REPORT FOR ").append(m).append("\n");
            r.append("Created on ").append(LocalDate.now()).append("\n\n");

            r.append("VIDEOS SUBMITTED\n");
            String sql = "SELECT c.name, COUNT(v.video_id) AS total FROM categories c "
                       + "LEFT JOIN videos v ON v.category_id = c.category_id "
                       + "AND DATE_FORMAT(v.submitted_at, '%Y-%m') = ? GROUP BY c.name ORDER BY c.name";
            try (Connection con = Database.connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        line(r, rs.getString("name"), rs.getString("total"));
                    }
                }
            }

            String byStatus = "SELECT COUNT(*) FROM videos "
                            + "WHERE DATE_FORMAT(submitted_at, '%Y-%m') = ? AND status = ?";
            r.append("\nVIDEO STATUS\n");
            line(r, "Pending", Database.number(byStatus, m, "PENDING").toString());
            line(r, "Approved", Database.number(byStatus, m, "APPROVED").toString());
            line(r, "Rejected", Database.number(byStatus, m, "REJECTED").toString());

            r.append("\nEMPLOYEES\n");
            line(r, "Active employees", Database.number("SELECT COUNT(*) FROM employees e "
                    + "JOIN users u ON u.user_id = e.user_id WHERE u.active").toString());
            line(r, "Hours worked", Database.number("SELECT SUM(hours) FROM work_hours "
                    + "WHERE DATE_FORMAT(work_date, '%Y-%m') = ?", m).toString());

            String paid = "SELECT SUM(amount) FROM payments "
                        + "WHERE DATE_FORMAT(paid_at, '%Y-%m') = ? AND payment_type = ?";
            BigDecimal videos = Database.number(paid, m, "VIDEO");
            BigDecimal salaries = Database.number(paid, m, "SALARY");
            r.append("\nMONEY PAID THIS MONTH\n");
            line(r, "Videos", Ui.money(videos));
            line(r, "Salaries", Ui.money(salaries));
            line(r, "Total", Ui.money(videos.add(salaries)));

            text.setText(r.toString());
            text.setCaretPosition(0);
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void line(StringBuilder r, String label, String value) {
        r.append(String.format("  %-24s %18s%n", label, value));
    }

    private void save() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("stepup-report.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(this, file.getName()
                + " already exists. Replace it?", "Save report",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Files.write(file.toPath(), text.getText().getBytes(StandardCharsets.UTF_8));
            Ui.info(this, "Report saved.");
        } catch (IOException e) {
            Ui.warn(this, "The file could not be saved: " + e.getMessage());
        }
    }
}
