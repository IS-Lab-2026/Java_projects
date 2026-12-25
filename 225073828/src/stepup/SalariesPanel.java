package stepup;

import java.sql.SQLException;
import java.time.YearMonth;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Admin tab: calculate and pay salaries for one month. */
public class SalariesPanel extends JPanel implements AdminFrame.Refreshable {

    private final JTable table = Ui.table();
    private final JTextField month = new JTextField(YearMonth.now().toString(), 8);
    private String shownMonth;   // the month that is now in the table

    public SalariesPanel() {
        AdminFrame.arrange(this, table,
                new JLabel("Month (YYYY-MM)"), month,
                AdminFrame.button("Calculate", this::load),
                AdminFrame.button("Pay selected employee", this::pay));
    }

    @Override
    public void load() {
        String m = Ui.readMonth(this, month.getText());
        if (m == null) {
            return;
        }
        try {
            Database.showInTable(table,
                    "SELECT e.employee_id AS 'ID', u.full_name AS 'Name', e.job_title AS 'Job', "
                  + "e.pay_type AS 'Pay type', e.pay_amount AS 'Pay amount', "
                  + Salary.HOURS + " AS 'Hours', IFNULL(p.amount, " + Salary.FORMULA + ") AS 'Salary', "
                  + "IF(p.payment_id IS NULL, 'No', 'Yes') AS 'Paid' "
                  + "FROM employees e JOIN users u ON u.user_id = e.user_id "
                  + "LEFT JOIN payments p ON p.user_id = u.user_id AND p.salary_month = ? "
                  + "WHERE u.active OR p.payment_id IS NOT NULL ORDER BY u.full_name", m, m, m);
            shownMonth = m;
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void pay() {
        String id = Ui.selected(this, table, 0);
        if (id == null) {
            return;
        }
        try {
            int added = Database.update(
                    "INSERT INTO payments (user_id, salary_month, payment_type, amount) "
                  + "SELECT e.user_id, ?, 'SALARY', " + Salary.FORMULA + " FROM employees e "
                  + "WHERE e.employee_id = ? AND " + Salary.FORMULA + " > 0",
                    shownMonth, shownMonth, id, shownMonth);
            if (added == 0) {
                Ui.warn(this, "This employee has no hours in " + shownMonth + ", so the salary is 0.");
            } else {
                Ui.info(this, "Salary for " + shownMonth + " saved.");
            }
            month.setText(shownMonth);
            load();
        } catch (SQLException e) {
            if (Ui.isDuplicate(e)) {
                Ui.warn(this, "This salary is already paid for " + shownMonth + ".");
            } else {
                Ui.dbError(this, e);
            }
        }
    }
}
