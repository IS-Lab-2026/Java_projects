package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/**
 * Purchase orders (buying from suppliers).
 * Flow:  Pending --(Admin approves)--> Approved --(Warehouse receives)--> Received (stock goes up)
 */
public class PurchaseOrdersFrame extends JFrame implements ActionListener {

    JTextField poField, supplierField, productField, qtyField, expectedField;
    JButton createBtn, approveBtn, receiveBtn, allBtn, openBtn, backBtn;
    JTextPane list;

    String listSql = "SELECT po.po_id AS `PO`, s.name AS Supplier, p.name AS Product, po.quantity AS Qty, "
            + "po.order_date AS Ordered, po.expected_date AS Expected, po.received_date AS Received, "
            + "po.status AS Status FROM purchase_orders po "
            + "JOIN suppliers s ON po.supplier_id = s.supplier_id "
            + "JOIN products p ON po.product_id = p.product_id ";

    public PurchaseOrdersFrame() {
        setTitle("SCM - Purchase Orders");
        setSize(1020, 470);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        poField       = Ui.row(this, "PO number", 20);
        supplierField = Ui.row(this, "Supplier ID", 55);
        productField  = Ui.row(this, "Product ID", 90);
        qtyField      = Ui.row(this, "Quantity", 125);
        expectedField = Ui.row(this, "Expected (yyyy-mm-dd)", 160);

        createBtn  = Ui.button(this, "Create PO",   20, 210, 150, this);
        approveBtn = Ui.button(this, "Approve",     185, 210, 150, this);
        receiveBtn = Ui.button(this, "Receive",     20, 250, 150, this);
        openBtn    = Ui.button(this, "Show Open",   185, 250, 150, this);
        allBtn     = Ui.button(this, "Show All",    20, 290, 150, this);
        backBtn    = Ui.button(this, "Back",        185, 290, 150, this);

        list = Ui.listPane(this, 360, 20, 630, 400);
        DB.showTable(list, listSql + "ORDER BY po.po_id DESC");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == allBtn) {
            DB.showTable(list, listSql + "ORDER BY po.po_id DESC");
        } else if (source == openBtn) {
            DB.showTable(list, listSql + "WHERE po.status <> 'Received' ORDER BY po.po_id");
        } else if (source == createBtn) {
            createPO();
        } else if (source == approveBtn) {
            approvePO();
        } else if (source == receiveBtn) {
            receivePO();
        }
    }

    private void createPO() {
        if (!Session.isRole("Admin") && !Session.isRole("Procurement Officer")) {
            JOptionPane.showMessageDialog(this, "Only Admin or a Procurement Officer can create purchase orders.");
            return;
        }
        try {
            int supplier = Integer.parseInt(supplierField.getText().trim());
            int product = Integer.parseInt(productField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be more than 0.");
                return;
            }
            String expected = expectedField.getText().trim();
            Object expectedValue = expected;
            if (expected.isEmpty()) {
                expectedValue = null;
            }
            int rows = DB.run("INSERT INTO purchase_orders (supplier_id, product_id, quantity, order_date, "
                    + "expected_date, status, created_by) VALUES (?, ?, ?, CURDATE(), ?, 'Pending', ?)",
                    supplier, product, qty, expectedValue, Session.username);
            if (rows == 1) {
                JOptionPane.showMessageDialog(this, "Purchase order " + DB.lastId() + " created (Pending).");
                DB.showTable(list, listSql + "ORDER BY po.po_id DESC");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Could not create. Check supplier ID, product ID and the date format.\n" + DB.error);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Supplier ID, product ID and quantity must be numbers.");
        }
    }

    private void approvePO() {
        if (!Session.isRole("Admin")) {
            JOptionPane.showMessageDialog(this, "Only Admin can approve purchase orders.");
            return;
        }
        int rows = DB.run("UPDATE purchase_orders SET status='Approved' WHERE po_id=? AND status='Pending'",
                poField.getText().trim());
        if (rows == 1) {
            JOptionPane.showMessageDialog(this, "Purchase order approved.");
            DB.showTable(list, listSql + "ORDER BY po.po_id DESC");
        } else {
            JOptionPane.showMessageDialog(this, "Only a Pending purchase order can be approved.");
        }
    }

    private void receivePO() {
        if (!Session.isRole("Admin") && !Session.isRole("Warehouse Manager")) {
            JOptionPane.showMessageDialog(this, "Only Admin or a Warehouse Manager can receive goods.");
            return;
        }
        String po = poField.getText().trim();
        String[] order = DB.getRow("SELECT product_id, quantity FROM purchase_orders WHERE po_id=? AND status='Approved'", po);
        if (order == null) {
            JOptionPane.showMessageDialog(this, "Only an Approved purchase order can be received.");
            return;
        }
        int productId = Integer.parseInt(order[0]);
        int qty = Integer.parseInt(order[1]);
        DB.run("UPDATE purchase_orders SET status='Received', received_date=CURDATE() WHERE po_id=?", po);
        DB.run("UPDATE products SET stock = stock + ? WHERE product_id=?", qty, productId);
        DB.logMovement(productId, "IN", qty, "Purchase order " + po);
        JOptionPane.showMessageDialog(this, "Goods received. " + qty + " units added to stock.");
        DB.showTable(list, listSql + "ORDER BY po.po_id DESC");
    }
}
