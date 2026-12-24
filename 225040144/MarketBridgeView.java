

package marketbridge;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;

public class MarketBridgeView extends JFrame {

    JTextField nameField = new JTextField();
    JTextField categoryField = new JTextField();
    JTextField priceField = new JTextField();
    JTextField quantityField = new JTextField();
    JTextField sellerField = new JTextField();
    JTextField phoneField = new JTextField();
    JTextField searchField = new JTextField(15);

    JButton addButton = new JButton("Add Product");
    JButton clearButton = new JButton("Clear");
    JButton searchButton = new JButton("Search");
    JButton showAllButton = new JButton("Show All");
    JButton deleteButton = new JButton("Delete Selected");
    JButton contactButton = new JButton("Contact Seller");

    JPanel formPanel = new JPanel(new GridLayout(7, 2, 6, 6));

    DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"Product", "Category", "Price", "Quantity", "Seller", "Phone"}, 0
    );

    JTable productTable = new JTable(tableModel);

    public MarketBridgeView(String role) {

        setTitle("Market Bridge - " + role);
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        

        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
            "MARKET BRIDGE - " + role,
            SwingConstants.CENTER
        );

        heading.setFont(heading.getFont().deriveFont(24f));

        add(heading, BorderLayout.NORTH);

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Product Information")
        );
        

        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);

        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Seller Name:"));
        formPanel.add(sellerField);

        formPanel.add(new JLabel("Seller Phone:"));
        formPanel.add(phoneField);

        formPanel.add(addButton);
        formPanel.add(clearButton);

        add(formPanel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel();
        

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.add(searchPanel, BorderLayout.NORTH);

        tablePanel.add(
            new JScrollPane(productTable),
            BorderLayout.CENTER
        );

        JPanel buttons = new JPanel();

        buttons.add(deleteButton);
        buttons.add(contactButton);

        tablePanel.add(buttons, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    public void configureForRole(String role) {

        boolean canAdd = role.equals("SELLER")
                      || role.equals("ADMIN");

        boolean isAdmin = role.equals("ADMIN");

        formPanel.setVisible(canAdd);

        deleteButton.setVisible(isAdmin);

        contactButton.setVisible(role.equals("BUYER"));
    }

    public void clearFields() {

        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        quantityField.setText("");
        sellerField.setText("");
        phoneField.setText("");
    }
}


