package stepup;

import java.sql.SQLException;
import javax.swing.JPanel;
import javax.swing.JTable;

/** Admin tab: approve, reject and pay submitted videos. */
public class VideosPanel extends JPanel implements AdminFrame.Refreshable {

    private final JTable table = Ui.table();

    public VideosPanel() {
        AdminFrame.arrange(this, table,
                AdminFrame.button("Approve", () -> setStatus("APPROVED")),
                AdminFrame.button("Reject", () -> setStatus("REJECTED")),
                AdminFrame.button("Pay creator", this::pay),
                AdminFrame.button("Refresh", this::load));
    }

    @Override
    public void load() {
        try {
            Database.showInTable(table,
                    "SELECT v.video_id AS 'ID', v.title AS 'Title', u.full_name AS 'Creator', "
                  + "c.name AS 'Category', v.video_link AS 'Link', v.status AS 'Status', "
                  + "IFNULL(p.amount, c.price) AS 'Price', IF(p.payment_id IS NULL, 'No', 'Yes') AS 'Paid' "
                  + "FROM videos v JOIN users u ON u.user_id = v.creator_id "
                  + "JOIN categories c ON c.category_id = v.category_id "
                  + "LEFT JOIN payments p ON p.video_id = v.video_id ORDER BY v.video_id DESC");
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void setStatus(String status) {
        String id = Ui.selected(this, table, 0);
        if (id == null) {
            return;
        }
        try {
            // A paid video keeps its status.
            int changed = Database.update("UPDATE videos SET status = ? WHERE video_id = ? "
                    + "AND video_id NOT IN (SELECT video_id FROM payments WHERE video_id IS NOT NULL)",
                    status, id);
            if (changed == 0) {
                Ui.warn(this, "This video is already paid, so its status cannot change.");
            }
            load();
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
            // The amount is the price of the video's category. Only approved videos are paid.
            int added = Database.update(
                    "INSERT INTO payments (user_id, video_id, payment_type, amount) "
                  + "SELECT v.creator_id, v.video_id, 'VIDEO', c.price FROM videos v "
                  + "JOIN categories c ON c.category_id = v.category_id "
                  + "WHERE v.video_id = ? AND v.status = 'APPROVED'", id);
            if (added == 0) {
                Ui.warn(this, "Approve the video before you pay it.");
            } else {
                Ui.info(this, "Payment saved.");
            }
            load();
        } catch (SQLException e) {
            if (Ui.isDuplicate(e)) {
                Ui.warn(this, "This video is already paid.");
            } else {
                Ui.dbError(this, e);
            }
        }
    }
}
