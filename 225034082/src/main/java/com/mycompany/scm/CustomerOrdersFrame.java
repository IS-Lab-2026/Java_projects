package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/**
 * Customer orders (selling to customers).
 * Creating an order takes the stock out immediately.
 * Status: Pending -> Packed (here) -> Shipped -> Delivered (both set by the Shipments screen).
 */
public class CustomerOrdersFrame extends JFrame implements ActionListener {

    JTextField orderField, customerField, productField, qtyField;
    JComboBox<String> statusBox;
    JButton checkBtn, createBtn, statusBtn, invoiceBtn, allBtn, pendingBtn, backBtn;
    JTextPane list;

    String listSql = "SELECT o.order_id AS `Order`, o.customer_name AS Customer, p.name AS Product, "
            + "o.quantity AS Qty, o.total AS Total, o.order_date AS Date, o.status AS Status "
            + "FROM customer_orders o JOIN products p ON o.product_id = p.product_id ";

    public CustomerOrdersFrame() {
        setTitle("SCM - Customer Orders");
        setSize(1020, 470);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        orderField    = Ui.row(this, "Order number", 20);
        customerField = Ui.row(this, "Customer name", 55);
        productField  = Ui.row(this, "Product ID", 90);
        qtyField      = Ui.row(this, "Quantity", 125);
        Ui.label(this, "New status", 20, 160, 125);
        statusBox = Ui.combo(this, new String[]{"Pending", "Packed"}, 150, 160, 185);

        checkBtn   = Ui.button(this, "Check Stock",   20, 210, 150, this);
        createBtn  = Ui.button(this, "Create Order",  185, 210, 150, this);
        statusBtn  = Ui.button(this, "Update Status", 20, 250, 150, this);
        invoiceBtn = Ui.button(this, "Invoice",       185, 250, 150, this);
        allBtn     = Ui.button(this, "Show All",      20, 290, 150, this);
        pendingBtn = Ui.button(this, "Show Pending",  185, 290, 150, this);
        backBtn    = Ui.button(this, "Back",          20, 330, 150, this);

        list = Ui.listPane(this, 360, 20, 630, 400);
        DB.showTable(list, listSql + "ORDER BY o.order_id DESC");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == allBtn) {
            DB.showTable(list, listSql + "ORDER BY o.order_id DESC");
        } else if (source == pendingBtn) {
            DB.showTable(list, listSql + "WHERE o.status = 'Pending' ORDER BY o.order_id");
        } else if (source == checkBtn) {
            String[] p = DB.getRow("SELECT name, stock, unit_price FROM products WHERE product_id=?",
                    productField.getText().trim());
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Product not found.");
            } else {
                JOptionPane.showMessageDialog(this, p[0] + "\nIn stock: " + p[1] + "\nPrice: " + p[2]);
            }
        } else if (source == createBtn) {
            createOrder();
        } else if (source == statusBtn) {
            changeStatus();
        } else if (source == invoiceBtn) {
            showInvoice(orderField.getText().trim());
        }
    }

    private void createOrder() {
        if (!Session.isRole("Admin") && !Session.isRole("Sales Officer")) {
            JOptionPane.showMessageDialog(this, "Only Admin or a Sales Officer can create customer orders.");
            return;
        }
        String customer = customerField.getText().trim();
        if (customer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name is required.");
            return;
        }
        int productId;
        int qty;
        try {
            productId = Integer.parseInt(productField.getText().trim());
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Product ID and quantity must be numbers.");
            return;
        }
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be more than 0.");
            return;
        }
        String[] p = DB.getRow("SELECT name, unit_price, stock FROM products WHERE product_id=?", productId);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Product not found.");
            return;
        }
        // take the stock out first; the database refuses if there is not enough
        int rows = DB.run("UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?", qty, productId, qty);
        if (rows != 1) {
            JOptionPane.showMessageDialog(this, "Not enough stock. Available: " + p[2]);
            return;
        }
        double total = Math.round(Double.parseDouble(p[1]) * qty * 100) / 100.0;
        rows = DB.run("INSERT INTO customer_orders (customer_name, product_id, quantity, total, order_date, status, created_by) "
                + "VALUES (?, ?, ?, ?, CURDATE(), 'Pending', ?)", customer, productId, qty, total, Session.username);
        if (rows != 1) {
            String problem = DB.error;
            DB.run("UPDATE products SET stock = stock + ? WHERE product_id = ?", qty, productId);   // give the stock back
            JOptionPane.showMessageDialog(this, "Order failed, stock restored.\n" + problem);
            return;
        }
        String orderId = DB.lastId();
        DB.logMovement(productId, "OUT", qty, "Customer order " + orderId);
        DB.showTable(list, listSql + "ORDER BY o.order_id DESC");
        showInvoice(orderId);
    }

    private void changeStatus() {
        String newStatus = statusBox.getSelectedItem().toString();
        int rows = DB.run("UPDATE customer_orders SET status=? WHERE order_id=? AND status IN ('Pending','Packed')",
                newStatus, orderField.getText().trim());
        if (rows == 1) {
            JOptionPane.showMessageDialog(this, "Order status is now " + newStatus + ".");
            DB.showTable(list, listSql + "ORDER BY o.order_id DESC");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Order not found, or already Shipped/Delivered (the Shipments screen controls that).");
        }
    }

    private void showInvoice(String orderId) {
        String[] o = DB.getRow("SELECT o.order_id, o.customer_name, p.name, o.quantity, p.unit_price, "
                + "o.total, o.order_date, o.status FROM customer_orders o "
                + "JOIN products p ON o.product_id = p.product_id WHERE o.order_id=?", orderId);
        if (o == null) {
            JOptionPane.showMessageDialog(this, "Order not found.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "INVOICE  #" + o[0] + "\n"
                + "Date: " + o[6] + "\n"
                + "Customer: " + o[1] + "\n"
                + "-----------------------------\n"
                + o[2] + "  x " + o[3] + "  @ " + o[4] + "\n"
                + "-----------------------------\n"
                + "TOTAL: " + o[5] + " RWF\n"
                + "Status: " + o[7]);
    }
}
