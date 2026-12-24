package com.mycompany.scm;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextPane;

/** Shows exactly which products are at or below their reorder level, and who supplies them. */
public class LowStockFrame extends JFrame implements ActionListener {

    JLabel countLabel;
    JButton refreshBtn, purchaseBtn, closeBtn;
    JTextPane list;

    public LowStockFrame() {
        setTitle("SCM - Low Stock");
        setSize(820, 420);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        countLabel = Ui.label(this, "", 20, 15, 500);
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));

        list = Ui.listPane(this, 20, 50, 770, 260);

        refreshBtn  = Ui.button(this, "Refresh",         20, 325, 150, this);
        purchaseBtn = Ui.button(this, "Purchase Orders", 185, 325, 170, this);
        closeBtn    = Ui.button(this, "Close",           370, 325, 150, this);
        Ui.enable(purchaseBtn, Session.canOpen("purchase"));

        load();
    }

    private void load() {
        DB.showTable(list, "SELECT p.product_id AS ID, p.name AS Product, p.stock AS Stock, "
                + "p.reorder_level AS Reorder, (p.reorder_level - p.stock) AS Shortfall, "
                + "s.name AS Supplier, s.phone AS `Supplier phone` "
                + "FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id "
                + "WHERE p.stock <= p.reorder_level ORDER BY Shortfall DESC");
        String count = DB.getValue("SELECT COUNT(*) FROM products WHERE stock <= reorder_level");
        if (count == null || count.equals("0")) {
            countLabel.setText("No product needs restocking.");
            countLabel.setForeground(new Color(0, 128, 0));
        } else {
            countLabel.setText(count + " product(s) need restocking:");
            countLabel.setForeground(Color.RED);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == refreshBtn) {
            load();
        } else if (source == purchaseBtn) {
            new PurchaseOrdersFrame().setVisible(true);
        } else if (source == closeBtn) {
            dispose();
        }
    }
}
