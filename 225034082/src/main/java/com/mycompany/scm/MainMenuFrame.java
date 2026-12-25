package com.mycompany.scm;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

/** Main menu: one button per module. A button is enabled only if the role may open it. */
public class MainMenuFrame extends JFrame implements ActionListener {

    JButton productsBtn, inventoryBtn, suppliersBtn, purchaseBtn, ordersBtn,
            shipmentsBtn, reportsBtn, usersBtn, logoutBtn, refreshBtn, lowStockBtn, accountBtn;
    JLabel alertLabel;

    public MainMenuFrame() {
        setTitle("SCM - Main Menu  [" + Ui.VERSION + "]");
        setSize(560, 410);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // the label is added BEFORE the band so it is drawn on top of it
        JLabel who = Ui.label(this, "Logged in: " + Session.fullName + "  (" + Session.role + ")", 20, 48, 450);
        who.setForeground(Color.WHITE);        // the band is dark, so use white text
        who.setOpaque(false);
        JLabel band = Ui.header(this, "Supply Chain Management", 560, 85);
        band.setVerticalAlignment(JLabel.TOP);                       // title at the top of the band
        band.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));

        productsBtn  = Ui.button(this, "Products",         20, 95, 160, this);
        inventoryBtn = Ui.button(this, "Inventory",       195, 95, 160, this);
        suppliersBtn = Ui.button(this, "Suppliers",       370, 95, 160, this);
        purchaseBtn  = Ui.button(this, "Purchase Orders",  20, 145, 160, this);
        ordersBtn    = Ui.button(this, "Customer Orders", 195, 145, 160, this);
        shipmentsBtn = Ui.button(this, "Shipments",       370, 145, 160, this);
        reportsBtn   = Ui.button(this, "Reports",          20, 195, 160, this);
        usersBtn     = Ui.button(this, "Users",           195, 195, 160, this);
        logoutBtn    = Ui.button(this, "Logout",          370, 195, 160, this);

        Ui.enable(productsBtn, Session.canOpen("products"));
        Ui.enable(inventoryBtn, Session.canOpen("inventory"));
        Ui.enable(suppliersBtn, Session.canOpen("suppliers"));
        Ui.enable(purchaseBtn, Session.canOpen("purchase"));
        Ui.enable(ordersBtn, Session.canOpen("orders"));
        Ui.enable(shipmentsBtn, Session.canOpen("shipments"));
        Ui.enable(reportsBtn, Session.canOpen("reports"));
        Ui.enable(usersBtn, Session.canOpen("users"));

        alertLabel = Ui.label(this, "", 20, 265, 510);
        alertLabel.setFont(new Font("Arial", Font.BOLD, 14));
        lowStockBtn = Ui.button(this, "View Low Stock", 20, 305, 160, this);
        refreshBtn = Ui.button(this, "Refresh alert", 195, 305, 160, this);
        accountBtn = Ui.button(this, "My Account", 370, 305, 160, this);   // every role can use this
        showAlert();
    }

    // counts products at or below their reorder level
    private void showAlert() {
        String count = DB.getValue("SELECT COUNT(*) FROM products WHERE stock <= reorder_level");
        if (count == null) {
            alertLabel.setText("Database not available.");
            alertLabel.setForeground(Ui.RED);
        } else if (count.equals("0")) {
            alertLabel.setText("Stock OK: no product is low.");
            alertLabel.setForeground(Ui.GREEN);
        } else {
            alertLabel.setText("LOW STOCK ALERT: " + count + " product(s) need restocking. Click View Low Stock.");
            alertLabel.setForeground(Ui.RED);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == productsBtn) {
            new ProductsFrame().setVisible(true);
        } else if (source == inventoryBtn) {
            new InventoryFrame().setVisible(true);
        } else if (source == suppliersBtn) {
            new SuppliersFrame().setVisible(true);
        } else if (source == purchaseBtn) {
            new PurchaseOrdersFrame().setVisible(true);
        } else if (source == ordersBtn) {
            new CustomerOrdersFrame().setVisible(true);
        } else if (source == shipmentsBtn) {
            new ShipmentsFrame().setVisible(true);
        } else if (source == reportsBtn) {
            new ReportsFrame().setVisible(true);
        } else if (source == usersBtn) {
            new UsersFrame().setVisible(true);
        } else if (source == accountBtn) {
            new AccountFrame().setVisible(true);
        } else if (source == lowStockBtn) {
            new LowStockFrame().setVisible(true);
        } else if (source == refreshBtn) {
            showAlert();
        } else if (source == logoutBtn) {
            Session.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
