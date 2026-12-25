
package marketbridge;

import java.util.List;
import javax.swing.JOptionPane;

public class MarketBridgeController {

    private ProductModel model;
    private MarketBridgeView view;
    private String role;

    public MarketBridgeController(
        ProductModel model,
        MarketBridgeView view,
        String role
    ) {

        this.model = model;
        this.view = view;
        this.role = role;

        view.configureForRole(role);

        view.addButton.addActionListener(e -> addProduct());

        view.clearButton.addActionListener(e -> view.clearFields());

        view.searchButton.addActionListener(e -> searchProducts());

        view.showAllButton.addActionListener(
            e -> refreshTable(model.getProducts())
        );

        view.deleteButton.addActionListener(e -> deleteSelected());

        view.contactButton.addActionListener(e -> contactSeller());

        refreshTable(model.getProducts());
    }

    private void addProduct() {

        if (!role.equals("SELLER") && !role.equals("ADMIN")) {
            JOptionPane.showMessageDialog(view, "Access denied!");
            return;
        }

        try {

            String name = view.nameField.getText().trim();
            String category = view.categoryField.getText().trim();
            String seller = view.sellerField.getText().trim();
            String phone = view.phoneField.getText().trim();

            if (name.isEmpty() || category.isEmpty()
                || seller.isEmpty() || phone.isEmpty()
                || view.priceField.getText().trim().isEmpty()
                || view.quantityField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(view, "Fill all fields!");
                return;
            }

            double price = Double.parseDouble(
                view.priceField.getText()
            );

            int quantity = Integer.parseInt(
                view.quantityField.getText()
            );

            if (price < 0 || quantity < 0) {
                JOptionPane.showMessageDialog(
                    view, "Price and quantity cannot be negative!"
                );
                return;
            }

            Product product = new Product(
                name, category, price, quantity, seller, phone
            );

            model.addProduct(product);

            refreshTable(model.getProducts());

            view.clearFields();

            JOptionPane.showMessageDialog(
                view, "Product added successfully!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                view, "Enter valid price and quantity!"
            );
        }
    }

    private void searchProducts() {

        String keyword = view.searchField.getText().trim();

        refreshTable(model.searchProducts(keyword));
    }

    private void deleteSelected() {

        if (!role.equals("ADMIN")) {
            JOptionPane.showMessageDialog(view, "Only admin can delete!");
            return;
        }

        int row = view.productTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Select a product first!");
            return;
        }

        String name = view.tableModel.getValueAt(row, 0).toString();
        String seller = view.tableModel.getValueAt(row, 4).toString();

        for (Product p : model.getProducts()) {

            if (p.getName().equals(name)
                && p.getSellerName().equals(seller)) {

                model.removeProduct(p);
                break;
            }
        }

        refreshTable(model.getProducts());
    }

    private void contactSeller() {

        if (!role.equals("BUYER")) {
            return;
        }

        int row = view.productTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Select a product first!");
            return;
        }

        String seller = view.tableModel.getValueAt(row, 4).toString();
        String phone = view.tableModel.getValueAt(row, 5).toString();

        JOptionPane.showMessageDialog(
            view,
            "Seller: " + seller + "\nPhone: " + phone
        );
    }

    private void refreshTable(List<Product> products) {

        view.tableModel.setRowCount(0);

        for (Product p : products) {

            view.tableModel.addRow(new Object[]{
                p.getName(),
                p.getCategory(),
                p.getPrice(),
                p.getQuantity(),
                p.getSellerName(),
                p.getPhone()
            });
        }
    }
}
