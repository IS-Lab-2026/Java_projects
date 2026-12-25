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
 * Shipments (delivery). A shipment can only be made for a Packed order.
 * Creating it sets the order to Shipped. Marking it Delivered sets the order to Delivered.
 */
public class ShipmentsFrame extends JFrame implements ActionListener {

    JTextField shipmentField, orderField, vehicleField, driverField, destinationField;
    JComboBox<String> statusBox;
    JButton createBtn, statusBtn, allBtn, openBtn, backBtn;
    JTextPane list;

    String listSql = "SELECT s.shipment_id AS ID, s.order_id AS `Order`, o.customer_name AS Customer, "
            + "s.vehicle AS Vehicle, s.driver AS Driver, s.destination AS Destination, "
            + "s.dispatch_date AS Dispatched, s.delivered_date AS Delivered, s.status AS Status "
            + "FROM shipments s JOIN customer_orders o ON s.order_id = o.order_id ";

    public ShipmentsFrame() {
        setTitle("SCM - Shipments");
        setSize(1060, 470);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        shipmentField    = Ui.row(this, "Shipment ID", 20);
        orderField       = Ui.row(this, "Order number", 55);
        vehicleField     = Ui.row(this, "Vehicle", 90);
        driverField      = Ui.row(this, "Driver", 125);
        destinationField = Ui.row(this, "Destination", 160);
        Ui.label(this, "New status", 20, 195, 125);
        statusBox = Ui.combo(this, new String[]{"Dispatched", "In Transit", "Delivered"}, 150, 195, 185);

        createBtn = Ui.button(this, "Create Shipment", 20, 245, 150, this);
        statusBtn = Ui.button(this, "Update Status",   185, 245, 150, this);
        openBtn   = Ui.button(this, "Not Delivered",   20, 285, 150, this);
        allBtn    = Ui.button(this, "Show All",        185, 285, 150, this);
        backBtn   = Ui.button(this, "Back",            20, 325, 150, this);

        list = Ui.listPane(this, 360, 20, 670, 400);
        DB.showTable(list, listSql + "ORDER BY s.shipment_id DESC");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == allBtn) {
            DB.showTable(list, listSql + "ORDER BY s.shipment_id DESC");
        } else if (source == openBtn) {
            DB.showTable(list, listSql + "WHERE s.status <> 'Delivered' ORDER BY s.shipment_id");
        } else if (source == createBtn) {
            createShipment();
        } else if (source == statusBtn) {
            updateShipment();
        }
    }

    private void createShipment() {
        if (!Session.isRole("Admin") && !Session.isRole("Logistics Officer")) {
            JOptionPane.showMessageDialog(this, "Only Admin or a Logistics Officer can create shipments.");
            return;
        }
        String order = orderField.getText().trim();
        String status = DB.getValue("SELECT status FROM customer_orders WHERE order_id=?", order);
        if (status == null) {
            JOptionPane.showMessageDialog(this, "Order not found.");
            return;
        }
        if (!status.equals("Packed")) {
            JOptionPane.showMessageDialog(this, "Only a Packed order can be shipped. This order is " + status + ".");
            return;
        }
        int rows = DB.run("INSERT INTO shipments (order_id, vehicle, driver, destination, dispatch_date, status) "
                + "VALUES (?, ?, ?, ?, CURDATE(), 'Dispatched')", order, vehicleField.getText().trim(),
                driverField.getText().trim(), destinationField.getText().trim());
        if (rows != 1) {
            JOptionPane.showMessageDialog(this, "Could not create shipment.\n" + DB.error);
            return;
        }
        DB.run("UPDATE customer_orders SET status='Shipped' WHERE order_id=?", order);
        JOptionPane.showMessageDialog(this, "Shipment created. The order is now Shipped.");
        DB.showTable(list, listSql + "ORDER BY s.shipment_id DESC");
    }

    private void updateShipment() {
        if (!Session.isRole("Admin") && !Session.isRole("Logistics Officer")) {
            JOptionPane.showMessageDialog(this, "Only Admin or a Logistics Officer can update shipments.");
            return;
        }
        String id = shipmentField.getText().trim();
        String newStatus = statusBox.getSelectedItem().toString();
        String order = DB.getValue("SELECT order_id FROM shipments WHERE shipment_id=? AND status <> 'Delivered'", id);
        if (order == null) {
            JOptionPane.showMessageDialog(this, "Shipment not found, or it is already Delivered.");
            return;
        }
        if (newStatus.equals("Delivered")) {
            DB.run("UPDATE shipments SET status='Delivered', delivered_date=CURDATE() WHERE shipment_id=?", id);
            DB.run("UPDATE customer_orders SET status='Delivered' WHERE order_id=?", order);
        } else {
            DB.run("UPDATE shipments SET status=? WHERE shipment_id=?", newStatus, id);
        }
        JOptionPane.showMessageDialog(this, "Shipment is now " + newStatus + ".");
        DB.showTable(list, listSql + "ORDER BY s.shipment_id DESC");
    }
}
