package pos.ui;

import pos.data.DataStore;
import pos.model.Product;
import pos.model.Sale;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainFrame extends JFrame {
    private static final int LOW_STOCK = 5;
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<Product> products = DataStore.loadProducts();
    private final List<Sale> sales = DataStore.loadSales();

    private final JComboBox<String> productBox = new JComboBox<>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Product", "Price (RWF)", "Stock", "Units Sold", "Revenue (RWF)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextArea logArea = new JTextArea(6, 30);
    private final JLabel totalLabel = new JLabel();

    public MainFrame() {
        super("Simple POS - Sales Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ----- Top: sale form and product actions -----
        JButton sellButton = new JButton("Record Sale");
        sellButton.addActionListener(e -> recordSale());
        JButton addButton = new JButton("Add Product");
        addButton.addActionListener(e -> addProduct());
        JButton restockButton = new JButton("Restock");
        restockButton.addActionListener(e -> restockProduct());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Record New Sale"));
        form.add(new JLabel("Product:"));
        form.add(productBox);
        form.add(new JLabel("Quantity:"));
        form.add(quantitySpinner);
        form.add(sellButton);
        form.add(Box.createHorizontalStrut(15));
        form.add(addButton);
        form.add(restockButton);
        form.add(refreshButton);
        add(form, BorderLayout.NORTH);

        // ----- Center: sales per product -----
        setupTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Sales per Product"));
        add(tableScroll, BorderLayout.CENTER);

        // ----- Bottom: log and total -----
        logArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Sales Log"));
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(logScroll, BorderLayout.CENTER);
        bottom.add(totalLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        refresh();
        setSize(760, 560);
        setLocationRelativeTo(null);
    }

    /** Shows low stock values in red. */
    private void setupTable() {
        table.setRowHeight(24);
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                boolean low = (int) value <= LOW_STOCK;
                c.setForeground(low && !selected ? Color.RED : t.getForeground());
                return c;
            }
        });
    }

    private void recordSale() {
        int index = productBox.getSelectedIndex();
        if (index < 0) {
            return;
        }
        Product p = products.get(index);
        int qty = (int) quantitySpinner.getValue();

        if (!p.sell(qty)) {
            showError("Not enough stock. " + p.getName() + " has only " + p.getStock() + " left.");
            return;
        }
        sales.add(new Sale(LocalDateTime.now().format(TIME_FORMAT), p.getName(), qty, qty * p.getPrice()));
        quantitySpinner.setValue(1);
        saveAndRefresh(index);
    }

    private void addProduct() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price (RWF):"));
        panel.add(priceField);
        panel.add(new JLabel("Starting stock:"));
        panel.add(stockField);

        if (JOptionPane.showConfirmDialog(this, panel, "Add Product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Product name cannot be empty.");
            return;
        }
        for (Product p : products) {
            if (p.getName().equalsIgnoreCase(name)) {
                showError("A product named \"" + name + "\" already exists.");
                return;
            }
        }
        try {
            int price = Integer.parseInt(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            if (price <= 0 || stock < 0) {
                throw new NumberFormatException();
            }
            products.add(new Product(name, price, stock, 0));
            saveAndRefresh(products.size() - 1);
        } catch (NumberFormatException ex) {
            showError("Price must be a positive number and stock cannot be negative.");
        }
    }

    private void restockProduct() {
        int index = productBox.getSelectedIndex();
        if (index < 0) {
            return;
        }
        Product p = products.get(index);
        String input = JOptionPane.showInputDialog(this,
                "Units to add to " + p.getName() + ":", "Restock", JOptionPane.PLAIN_MESSAGE);
        if (input == null) {
            return;
        }
        try {
            int qty = Integer.parseInt(input.trim());
            if (qty <= 0) {
                throw new NumberFormatException();
            }
            p.restock(qty);
            saveAndRefresh(index);
        } catch (NumberFormatException ex) {
            showError("Please enter a positive whole number.");
        }
    }

    private void saveAndRefresh(int selectIndex) {
        DataStore.save(products, sales);
        refresh();
        productBox.setSelectedIndex(selectIndex);
    }

    /** Rebuilds the combo box, table, log and total from the current data. */
    private void refresh() {
        productBox.removeAllItems();
        tableModel.setRowCount(0);
        int total = 0;
        for (Product p : products) {
            productBox.addItem(p.getName());
            tableModel.addRow(new Object[]{
                    p.getName(), p.getPrice(), p.getStock(), p.getUnitsSold(), p.getRevenue()});
            total += p.getRevenue();
        }

        StringBuilder log = new StringBuilder();
        for (Sale s : sales) {
            log.append(s).append('\n');
        }
        logArea.setText(log.toString());
        logArea.setCaretPosition(logArea.getDocument().getLength());

        totalLabel.setText("Total sales: " + total + " RWF");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
