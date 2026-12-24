package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/** Supplier records: add, update, delete, and see which products a supplier provides. */
public class SuppliersFrame extends JFrame implements ActionListener {

    JTextField idField, nameField, phoneField, emailField, addressField;
    JButton loadBtn, addBtn, updateBtn, deleteBtn, clearBtn, productsBtn, allBtn, backBtn;
    JTextPane list;

    String listSql = "SELECT supplier_id AS ID, name AS Name, phone AS Phone, email AS Email, "
            + "address AS Address FROM suppliers ORDER BY supplier_id";

    public SuppliersFrame() {
        setTitle("SCM - Suppliers");
        setSize(960, 470);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        idField      = Ui.row(this, "Supplier ID", 20);
        nameField    = Ui.row(this, "Name", 55);
        phoneField   = Ui.row(this, "Phone", 90);
        emailField   = Ui.row(this, "Email", 125);
        addressField = Ui.row(this, "Address", 160);

        loadBtn     = Ui.button(this, "Load by ID",       20, 210, 150, this);
        addBtn      = Ui.button(this, "Add",              185, 210, 150, this);
        updateBtn   = Ui.button(this, "Update",           20, 250, 150, this);
        deleteBtn   = Ui.button(this, "Delete",           185, 250, 150, this);
        productsBtn = Ui.button(this, "Products Supplied", 20, 290, 150, this);
        clearBtn    = Ui.button(this, "Clear",            185, 290, 150, this);
        allBtn      = Ui.button(this, "Show All",         20, 330, 150, this);
        backBtn     = Ui.button(this, "Back",             185, 330, 150, this);

        list = Ui.listPane(this, 360, 20, 570, 400);
        DB.showTable(list, listSql);
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        String id = idField.getText().trim();
        String name = nameField.getText().trim();

        if (source == backBtn) {
            dispose();
        } else if (source == clearBtn) {
            clearFields();
        } else if (source == allBtn) {
            DB.showTable(list, listSql);
        } else if (source == loadBtn) {
            String[] row = DB.getRow("SELECT name, phone, email, address FROM suppliers WHERE supplier_id=?", id);
            if (row == null) {
                JOptionPane.showMessageDialog(this, "Supplier not found.");
                return;
            }
            nameField.setText(row[0]);
            phoneField.setText(Ui.text(row[1]));
            emailField.setText(Ui.text(row[2]));
            addressField.setText(Ui.text(row[3]));
        } else if (source == productsBtn) {
            DB.showTable(list, "SELECT product_id AS ID, name AS Product, category AS Category, "
                    + "stock AS Stock, unit_price AS Price FROM products WHERE supplier_id=?", id);
        } else if (source == addBtn) {
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Supplier name is required.");
                return;
            }
            int rows = DB.run("INSERT INTO suppliers (name, phone, email, address) VALUES (?, ?, ?, ?)",
                    name, phoneField.getText().trim(), emailField.getText().trim(), addressField.getText().trim());
            if (rows == 1) {
                JOptionPane.showMessageDialog(this, "Supplier added.");
                DB.showTable(list, listSql);
            } else {
                JOptionPane.showMessageDialog(this, "Could not add supplier.\n" + DB.error);
            }
        } else if (source == updateBtn) {
            int rows = DB.run("UPDATE suppliers SET name=?, phone=?, email=?, address=? WHERE supplier_id=?",
                    name, phoneField.getText().trim(), emailField.getText().trim(), addressField.getText().trim(), id);
            if (rows == 1) {
                JOptionPane.showMessageDialog(this, "Supplier updated.");
                DB.showTable(list, listSql);
            } else {
                JOptionPane.showMessageDialog(this, "Supplier not found.\n" + DB.error);
            }
        } else if (source == deleteBtn) {
            int answer = JOptionPane.showConfirmDialog(this, "Delete supplier " + id + "?");
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            int rows = DB.run("DELETE FROM suppliers WHERE supplier_id=?", id);
            if (rows == 1) {
                JOptionPane.showMessageDialog(this, "Supplier deleted.");
                clearFields();
                DB.showTable(list, listSql);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Cannot delete. The supplier may have purchase orders.\n" + DB.error);
            }
        }
    }
}
