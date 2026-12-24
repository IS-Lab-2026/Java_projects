package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/** Product catalogue: add, update, delete, load by ID and search. */
public class ProductsFrame extends JFrame implements ActionListener {

    JTextField idField, nameField, categoryField, priceField, stockField, reorderField, supplierField, searchField;
    JButton loadBtn, addBtn, updateBtn, deleteBtn, clearBtn, searchBtn, allBtn, backBtn;
    JTextPane list;

    String listSql = "SELECT p.product_id AS ID, p.name AS Name, p.category AS Category, "
            + "p.unit_price AS Price, p.stock AS Stock, p.reorder_level AS Reorder, "
            + "s.name AS Supplier FROM products p LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id";

    public ProductsFrame() {
        setTitle("SCM - Products");
        setSize(1020, 520);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        idField       = Ui.row(this, "Product ID", 20);
        nameField     = Ui.row(this, "Name", 55);
        categoryField = Ui.row(this, "Category", 90);
        priceField    = Ui.row(this, "Unit price", 125);
        stockField    = Ui.row(this, "Opening stock", 160);
        reorderField  = Ui.row(this, "Reorder level", 195);
        supplierField = Ui.row(this, "Supplier ID", 230);

        loadBtn   = Ui.button(this, "Load by ID", 20, 280, 150, this);
        addBtn    = Ui.button(this, "Add",        185, 280, 150, this);
        updateBtn = Ui.button(this, "Update",     20, 320, 150, this);
        deleteBtn = Ui.button(this, "Delete",     185, 320, 150, this);
        clearBtn  = Ui.button(this, "Clear",      20, 360, 150, this);
        backBtn   = Ui.button(this, "Back",       185, 360, 150, this);

        Ui.label(this, "Search name / category", 360, 20, 180);
        searchField = Ui.field(this, 540, 20, 200);
        searchBtn = Ui.button(this, "Search",   750, 18, 100, this);
        allBtn    = Ui.button(this, "Show All", 860, 18, 110, this);

        list = Ui.listPane(this, 360, 60, 630, 400);
        DB.showTable(list, listSql + " ORDER BY p.product_id");
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("");
        supplierField.setText("");
    }

    // supplier id box: empty means "no supplier" (null)
    private Object supplierValue() {
        String text = supplierField.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        return Integer.parseInt(text);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == clearBtn) {
            clearFields();
        } else if (source == allBtn) {
            DB.showTable(list, listSql + " ORDER BY p.product_id");
        } else if (source == searchBtn) {
            String like = "%" + searchField.getText().trim() + "%";
            DB.showTable(list, listSql + " WHERE p.name LIKE ? OR p.category LIKE ? ORDER BY p.product_id", like, like);
        } else if (source == loadBtn) {
            String[] row = DB.getRow("SELECT name, category, unit_price, stock, reorder_level, supplier_id "
                    + "FROM products WHERE product_id=?", idField.getText().trim());
            if (row == null) {
                JOptionPane.showMessageDialog(this, "Product not found.");
                return;
            }
            nameField.setText(row[0]);
            categoryField.setText(Ui.text(row[1]));
            priceField.setText(row[2]);
            stockField.setText(row[3]);
            reorderField.setText(row[4]);
            supplierField.setText(Ui.text(row[5]));
        } else {
            saveChanges(source);
        }
    }

    // Add / Update / Delete (they need number checking, so they are together)
    private void saveChanges(Object source) {
        try {
            if (source == addBtn || source == updateBtn) {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Product name is required.");
                    return;
                }
                String category = categoryField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int reorder = Integer.parseInt(reorderField.getText().trim());
                Object supplier = supplierValue();

                if (source == addBtn) {
                    int stock = Integer.parseInt(stockField.getText().trim());
                    int rows = DB.run("INSERT INTO products (name, category, unit_price, stock, reorder_level, supplier_id) "
                            + "VALUES (?, ?, ?, ?, ?, ?)", name, category, price, stock, reorder, supplier);
                    if (rows == -1) {
                        JOptionPane.showMessageDialog(this, "Could not add product.\n" + DB.error);
                        return;
                    }
                    if (stock > 0) {
                        DB.logMovement(Integer.parseInt(DB.lastId()), "IN", stock, "Opening stock");
                    }
                    JOptionPane.showMessageDialog(this, "Product added.");
                } else {
                    int id = Integer.parseInt(idField.getText().trim());
                    // stock is NOT changed here: use the Inventory screen so every change is recorded
                    int rows = DB.run("UPDATE products SET name=?, category=?, unit_price=?, reorder_level=?, supplier_id=? "
                            + "WHERE product_id=?", name, category, price, reorder, supplier, id);
                    if (rows == 1) {
                        JOptionPane.showMessageDialog(this, "Product updated (stock is changed in Inventory).");
                    } else {
                        JOptionPane.showMessageDialog(this, "Update failed. Check the Product ID and supplier ID.\n" + DB.error);
                        return;
                    }
                }
            } else {
                int id = Integer.parseInt(idField.getText().trim());
                int answer = JOptionPane.showConfirmDialog(this, "Delete product " + id + " and its history?");
                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
                int rows = DB.run("DELETE FROM products WHERE product_id=?", id);
                if (rows == 1) {
                    JOptionPane.showMessageDialog(this, "Product deleted.");
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Product not found.\n" + DB.error);
                    return;
                }
            }
            DB.showTable(list, listSql + " ORDER BY p.product_id");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price, stock, reorder level and IDs must be numbers.");
        }
    }
}
