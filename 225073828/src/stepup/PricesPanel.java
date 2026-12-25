package stepup;

import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Admin tab: video categories and how much one video pays. */
public class PricesPanel extends JPanel implements AdminFrame.Refreshable {

    private final JTable table = Ui.table();
    private final JTextField name = new JTextField(14);
    private final JTextField price = new JTextField(10);

    public PricesPanel() {
        AdminFrame.arrange(this, table,
                new JLabel("Category"), name, new JLabel("Price for one video"), price,
                AdminFrame.button("Save", this::save));
        // Clicking a row copies it into the fields, ready to edit.
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                name.setText(table.getValueAt(row, 1).toString());
                price.setText(table.getValueAt(row, 2).toString());
            }
        });
    }

    @Override
    public void load() {
        try {
            Database.showInTable(table, "SELECT category_id AS 'ID', name AS 'Category', "
                    + "price AS 'Price for one video' FROM categories ORDER BY name");
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void save() {
        String category = name.getText().trim();
        if (category.isEmpty()) {
            Ui.warn(this, "Write the category name.");
            return;
        }
        BigDecimal amount = Ui.readAmount(this, price.getText());
        if (amount == null) {
            return;
        }
        try {
            // New name = new category. Existing name = change its price.
            Database.update("INSERT INTO categories (name, price) VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE price = VALUES(price)", category, amount);
            name.setText("");
            price.setText("");
            load();
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }
}
