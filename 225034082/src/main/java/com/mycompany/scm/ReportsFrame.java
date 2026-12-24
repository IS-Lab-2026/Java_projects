package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTextPane;

/** Reports: every button runs one SELECT and shows the result as a table. */
public class ReportsFrame extends JFrame implements ActionListener {

    JButton stockBtn, lowBtn, ordersBtn, summaryBtn, supplierBtn, shipmentsBtn, movesBtn, backBtn;
    JTextPane list;

    public ReportsFrame() {
        setTitle("SCM - Reports");
        setSize(960, 470);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        stockBtn     = Ui.button(this, "Stock Levels",         20, 20, 190, this);
        lowBtn       = Ui.button(this, "Low Stock",            20, 60, 190, this);
        ordersBtn    = Ui.button(this, "Customer Orders",      20, 100, 190, this);
        summaryBtn   = Ui.button(this, "Order Summary",        20, 140, 190, this);
        supplierBtn  = Ui.button(this, "Supplier Performance", 20, 180, 190, this);
        shipmentsBtn = Ui.button(this, "Shipments",            20, 220, 190, this);
        movesBtn     = Ui.button(this, "Stock Movements",      20, 260, 190, this);
        backBtn      = Ui.button(this, "Back",                 20, 320, 190, this);

        list = Ui.listPane(this, 230, 20, 700, 400);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == stockBtn) {
            DB.showTable(list, "SELECT product_id AS ID, name AS Product, category AS Category, stock AS Stock, "
                    + "unit_price AS Price, stock * unit_price AS `Stock value` FROM products ORDER BY product_id");
        } else if (source == lowBtn) {
            DB.showTable(list, "SELECT p.name AS Product, p.stock AS Stock, p.reorder_level AS Reorder, "
                    + "s.name AS Supplier FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id "
                    + "WHERE p.stock <= p.reorder_level ORDER BY p.stock");
        } else if (source == ordersBtn) {
            DB.showTable(list, "SELECT o.order_id AS `Order`, o.customer_name AS Customer, p.name AS Product, "
                    + "o.quantity AS Qty, o.total AS Total, o.order_date AS Date, o.status AS Status "
                    + "FROM customer_orders o JOIN products p ON o.product_id = p.product_id ORDER BY o.order_id DESC");
        } else if (source == summaryBtn) {
            DB.showTable(list, "SELECT status AS Status, COUNT(*) AS Orders, SUM(total) AS `Total value` "
                    + "FROM customer_orders GROUP BY status");
        } else if (source == supplierBtn) {
            DB.showTable(list, "SELECT s.name AS Supplier, COUNT(*) AS `Received POs`, "
                    + "SUM(po.received_date <= po.expected_date) AS `On time`, "
                    + "ROUND(100 * SUM(po.received_date <= po.expected_date) / COUNT(*)) AS `On-time %` "
                    + "FROM purchase_orders po JOIN suppliers s ON po.supplier_id = s.supplier_id "
                    + "WHERE po.status = 'Received' GROUP BY s.supplier_id, s.name");
        } else if (source == shipmentsBtn) {
            DB.showTable(list, "SELECT s.shipment_id AS ID, s.order_id AS `Order`, o.customer_name AS Customer, "
                    + "s.destination AS Destination, s.driver AS Driver, s.status AS Status "
                    + "FROM shipments s JOIN customer_orders o ON s.order_id = o.order_id ORDER BY s.shipment_id DESC");
        } else if (source == movesBtn) {
            DB.showTable(list, "SELECT m.moved_at AS `When`, p.name AS Product, m.move_type AS Type, "
                    + "m.quantity AS Qty, m.reason AS Reason, m.moved_by AS `By` "
                    + "FROM stock_movements m JOIN products p ON m.product_id = p.product_id "
                    + "ORDER BY m.movement_id DESC LIMIT 100");
        }
    }
}
