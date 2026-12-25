package stepup;

import java.sql.SQLException;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/** Admin tab: a list of all money paid. */
public class PaymentsPanel extends JPanel implements AdminFrame.Refreshable {

    private final JTable table = Ui.table();
    private final JLabel total = new JLabel();

    public PaymentsPanel() {
        AdminFrame.arrange(this, table, AdminFrame.button("Refresh", this::load), total);
    }

    @Override
    public void load() {
        try {
            Database.showInTable(table,
                    "SELECT p.payment_id AS 'ID', u.full_name AS 'Paid to', p.payment_type AS 'Type', "
                  + "IFNULL(v.title, CONCAT('Salary ', p.salary_month)) AS 'For', "
                  + "p.amount AS 'Amount', DATE_FORMAT(p.paid_at, '%Y-%m-%d %H:%i') AS 'Paid on' "
                  + "FROM payments p JOIN users u ON u.user_id = p.user_id "
                  + "LEFT JOIN videos v ON v.video_id = p.video_id ORDER BY p.payment_id DESC");
            total.setText("  Total paid: "
                    + Ui.money(Database.number("SELECT SUM(amount) FROM payments")));
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }
}
