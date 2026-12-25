package stepup;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Employee or journalist: record working hours and see salary payments. */
public class EmployeeFrame extends JFrame {

    private final int userId;
    private final JTextField date = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField hours = new JTextField(12);
    private final JTable hoursTable = Ui.table();
    private final JTable paymentsTable = Ui.table();
    private final JLabel salary = new JLabel();

    public EmployeeFrame(int userId, String name) {
        super("Step Up Media - Employee");
        this.userId = userId;

        JButton save = new JButton("Save hours");
        save.addActionListener(e -> saveHours());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        row.setBorder(BorderFactory.createTitledBorder("Record my working hours"));
        row.add(new JLabel("Date (YYYY-MM-DD)"));
        row.add(date);
        row.add(new JLabel("Hours"));
        row.add(hours);
        row.add(save);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My hours", new JScrollPane(hoursTable));
        tabs.addTab("My payments", new JScrollPane(paymentsTable));

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        body.add(row, BorderLayout.NORTH);
        body.add(tabs, BorderLayout.CENTER);
        body.add(salary, BorderLayout.SOUTH);

        add(Ui.header(this, "Welcome, " + name), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        load();
    }

    private void load() {
        try {
            Database.showInTable(hoursTable,
                    "SELECT w.work_date AS 'Date', w.hours AS 'Hours' FROM work_hours w "
                  + "JOIN employees e ON e.employee_id = w.employee_id "
                  + "WHERE e.user_id = ? ORDER BY w.work_date DESC", userId);
            Database.showInTable(paymentsTable,
                    "SELECT salary_month AS 'Month', amount AS 'Amount', DATE_FORMAT(paid_at, '%Y-%m-%d %H:%i') AS 'Paid on' "
                  + "FROM payments WHERE user_id = ? ORDER BY payment_id DESC", userId);
            String month = YearMonth.now().toString();
            BigDecimal amount = Database.number(
                    "SELECT " + Salary.FORMULA + " FROM employees e WHERE e.user_id = ?", month, userId);
            salary.setText("Salary for " + month + " until now: " + Ui.money(amount));
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void saveHours() {
        LocalDate day;
        try {
            day = LocalDate.parse(date.getText().trim());
        } catch (DateTimeParseException e) {
            Ui.warn(this, "Write the date like this: " + LocalDate.now());
            return;
        }
        if (day.isAfter(LocalDate.now())) {
            Ui.warn(this, "You cannot record hours for a future date.");
            return;
        }
        BigDecimal worked = Ui.readAmount(this, hours.getText());
        if (worked == null) {
            return;
        }
        if (worked.compareTo(new BigDecimal("24")) > 0) {
            Ui.warn(this, "One day has only 24 hours.");
            return;
        }
        try {
            BigDecimal alreadyPaid = Database.number(
                    "SELECT COUNT(*) FROM payments WHERE user_id = ? AND salary_month = ?",
                    userId, YearMonth.from(day).toString());
            if (alreadyPaid.signum() > 0) {
                Ui.warn(this, "The salary of this month is already paid, so hours cannot be added.");
                return;
            }
            Database.update("INSERT INTO work_hours (employee_id, work_date, hours) "
                    + "VALUES ((SELECT employee_id FROM employees WHERE user_id = ?), ?, ?)",
                    userId, day.toString(), worked);
            hours.setText("");
            load();
        } catch (SQLException e) {
            if (Ui.isDuplicate(e)) {
                Ui.warn(this, "You already recorded hours for " + day + ".");
            } else {
                Ui.dbError(this, e);
            }
        }
    }
}
