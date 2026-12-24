package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/** Inventory: stock in, stock out, stock levels, low-stock alerts and movement history. */
public class InventoryFrame extends JFrame implements ActionListener {

    JTextField idField, qtyField, reasonField;
    JButton inBtn, outBtn, levelsBtn, lowBtn, movesBtn, backBtn;
    JTextPane list;

    String levelsSql = "SELECT product_id AS ID, name AS Product, stock AS Stock, reorder_level AS Reorder, "
            + "IF(stock <= reorder_level, 'LOW', 'OK') AS Status FROM products ORDER BY product_id";

    public InventoryFrame() {
        setTitle("SCM - Inventory");
        setSize(960, 470);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        idField     = Ui.row(this, "Product ID", 20);
        qtyField    = Ui.row(this, "Quantity", 55);
        reasonField = Ui.row(this, "Reason", 90);

        inBtn     = Ui.button(this, "Stock In",       20, 140, 150, this);
        outBtn    = Ui.button(this, "Stock Out",      185, 140, 150, this);
        levelsBtn = Ui.button(this, "Stock Levels",   20, 180, 150, this);
        lowBtn    = Ui.button(this, "Low Stock Only", 185, 180, 150, this);
        movesBtn  = Ui.button(this, "Movements",      20, 220, 150, this);
        backBtn   = Ui.button(this, "Back",           185, 220, 150, this);

        list = Ui.listPane(this, 360, 20, 570, 400);
        DB.showTable(list, levelsSql);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == levelsBtn) {
            DB.showTable(list, levelsSql);
        } else if (source == lowBtn) {
            DB.showTable(list, "SELECT product_id AS ID, name AS Product, stock AS Stock, "
                    + "reorder_level AS Reorder FROM products WHERE stock <= reorder_level ORDER BY stock");
        } else if (source == movesBtn) {
            DB.showTable(list, "SELECT m.movement_id AS ID, p.name AS Product, m.move_type AS Type, "
                    + "m.quantity AS Qty, m.reason AS Reason, m.moved_by AS `By`, m.moved_at AS `When` "
                    + "FROM stock_movements m JOIN products p ON m.product_id = p.product_id "
                    + "ORDER BY m.movement_id DESC LIMIT 100");
        } else {
            moveStock(source);
        }
    }

    // Stock In / Stock Out
    private void moveStock(Object source) {
        int id;
        int qty;
        try {
            id = Integer.parseInt(idField.getText().trim());
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Product ID and quantity must be numbers.");
            return;
        }
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be more than 0.");
            return;
        }
        String reason = reasonField.getText().trim();

        if (source == inBtn) {
            if (reason.isEmpty()) {
                reason = "Stock received";
            }
            int rows = DB.run("UPDATE products SET stock = stock + ? WHERE product_id = ?", qty, id);
            if (rows != 1) {
                JOptionPane.showMessageDialog(this, "Product not found.");
                return;
            }
            DB.logMovement(id, "IN", qty, reason);
            JOptionPane.showMessageDialog(this, "Stock added.");
        } else {
            if (reason.isEmpty()) {
                reason = "Stock issued";
            }
            // the "AND stock >= ?" makes the database refuse to go below zero
            int rows = DB.run("UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?", qty, id, qty);
            if (rows != 1) {
                JOptionPane.showMessageDialog(this, "Not enough stock (or product not found).");
                return;
            }
            DB.logMovement(id, "OUT", qty, reason);
            String[] p = DB.getRow("SELECT name, stock, reorder_level FROM products WHERE product_id=?", id);
            if (p != null && Integer.parseInt(p[1]) <= Integer.parseInt(p[2])) {
                JOptionPane.showMessageDialog(this, "LOW STOCK ALERT!\n" + p[0] + " has only " + p[1]
                        + " left (reorder level " + p[2] + ").\nCreate a purchase order.");
            } else {
                JOptionPane.showMessageDialog(this, "Stock removed.");
            }
        }
        DB.showTable(list, levelsSql);
    }
}
