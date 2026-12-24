/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.corpstock;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author JustKay
 */
public class Dashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dashboard.class.getName());


    private String currentFirmId = "FIRM-01";
    private String currentRole = "Admin";
private final InventoryStore store = InventoryStore.getInstance();

public Dashboard() {
    initComponents();
    setLocationRelativeTo(null);
    setupCardsAndData();
}

public Dashboard(String firmId) {
    initComponents();
    setLocationRelativeTo(null);
    if (firmId != null && !firmId.trim().isEmpty()) {
        this.currentFirmId = firmId.trim();
    }
    setupCardsAndData();
    
}

public Dashboard(String firmId, String role) {
    initComponents();
    setLocationRelativeTo(null);
    if (firmId != null && !firmId.trim().isEmpty()) {
        this.currentFirmId = firmId.trim();
    }
    if (role != null && !role.trim().isEmpty()) {
        this.currentRole = role.trim();
    }
    setupCardsAndData();
}

private String normalizedRole() {
        return currentRole == null ? "" : currentRole.trim();
    }

    private boolean isAdmin() {
        return "Admin".equalsIgnoreCase(normalizedRole());
    }

    private boolean canManageInventory() {
        String r = normalizedRole();
        return "Admin".equalsIgnoreCase(r)
                || "Inventory Manager".equalsIgnoreCase(r);
    }

    private boolean canManageStock() {
        String r = normalizedRole();
        return "Admin".equalsIgnoreCase(r)
                || "Stock Clerk".equalsIgnoreCase(r)
                || "Stock".equalsIgnoreCase(r);
    }

    private void applyRolePermissions() {
        boolean admin = isAdmin();
        boolean inventoryAccess = canManageInventory();
        boolean stockAccess = canManageStock();

        // Sidebar navigation visibility
        user.setVisible(admin);
        user.setEnabled(admin);

        
        stocks.setVisible(stockAccess);
        stocks.setEnabled(stockAccess);

        // Products panel: Add Product button (Admin + Inventory Manager only)
        addProductbtn.setVisible(inventoryAccess);
        addProductbtn.setEnabled(inventoryAccess);

        // Stock Operations panel: Record controls (Admin + Stock Clerk only)
        jComboBox1.setEnabled(stockAccess);
        jComboBox2.setEnabled(stockAccess);
        jSpinner1.setEnabled(stockAccess);
        jComboBox3.setEnabled(stockAccess);
        jTextField1.setEnabled(stockAccess);
        jButton2.setVisible(stockAccess);
        jButton2.setEnabled(stockAccess);

        // User Management panel: Add Staff & Edit Firm (Admin only)
        button1.setVisible(admin);
        button1.setEnabled(admin);
        jButton1.setVisible(admin);
        jButton1.setEnabled(admin);

        // Redirect away if current panel is restricted
        if ((!admin && UserPanel.isVisible()) || (!stockAccess && StocksPanel.isVisible())) {
            setActiveNav(jLabel1);
            CardLayout card = (CardLayout) mainContentPanel.getLayout();
            card.show(mainContentPanel, "dashboardPanel");
        }

        panel1.validate();
        ProductsPanel.validate();
        StocksPanel.validate();
        UserPanel.validate();
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }
    
    private void showStocksOperations() {
        if (!canManageStock()) {
            JOptionPane.showMessageDialog(this, "Only Admin and Stock Clerk users can access Stock Operations.");
            return;
        }
        setActiveNav(stocks); // replace with your Stocks Op JLabel variable
        refreshStocksPanel();
        CardLayout card = (CardLayout) mainContentPanel.getLayout();
        card.show(mainContentPanel, "stocksPanel");
    }

    private void setupCardsAndData() {
    mainContentPanel.add(DashboardPanel, "dashboardPanel");
    mainContentPanel.add(ProductsPanel, "productsPanel");
    mainContentPanel.add(UserPanel, "userPanel");
    mainContentPanel.add(StocksPanel, "stocksPanel");

    welcomeLabel.setText(store.getCompanyName(currentFirmId) + " - " + currentRole);
    initStocksPanelControls();
    setActiveNav(jLabel1);
    refreshAllData();
    applyRolePermissions();

    CardLayout card = (CardLayout) mainContentPanel.getLayout();
    card.show(mainContentPanel, "dashboardPanel");
}



    private void setActiveNav(JLabel activeLabel) {
        JLabel[] navLabels = { jLabel1, jLabel2, stocks, user };
        Color normalBg = panel1.getBackground();

        for (JLabel lbl : navLabels) {
            if (lbl != null) {
                lbl.setOpaque(true);
                lbl.setBackground(normalBg);
                lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN));
            }
        }

        if (activeLabel != null) {
            activeLabel.setOpaque(true);
            activeLabel.setFont(activeLabel.getFont().deriveFont(Font.BOLD));
        }
    }

    private void refreshAllData() {
        refreshDashboard();
        refreshProductsTable();
        refreshStaffAndFirm();
        initStocksPanelControls();
        refreshStocksPanel();
    }

    private void refreshDashboard() {
        totalL.setText(String.valueOf(store.getTotalProducts(currentFirmId)));
        stockL.setText(String.format("%.2f", store.getTotalStockValue(currentFirmId)));
        lowL.setText(String.valueOf(store.getLowStockCount(currentFirmId)));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Time", "SKU", "Product", "Type"}, 0
        );
        List<StockMovement> movements = store.getRecentMovements(currentFirmId);
        for (StockMovement m : movements) {
            model.addRow(new Object[]{
                m.getTimestamp(),
                m.getSku(),
                m.getProductName(),
                m.getType()
            });
        }
        jTable1.setModel(model);
    }

    private void refreshProductsTable() {
        String query = search.getText();
        String selectedCat = category.getSelectedItem() != null
                ? category.getSelectedItem().toString()
                : "All";

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"SKU", "Name", "Category", "Price", "Qty", "Status"}, 0
        );
        List<Product> products = store.filterProducts(currentFirmId, query, selectedCat);
        for (Product p : products) {
            String status = p.isLowStock() ? "Low Stock" : "OK";
            model.addRow(new Object[]{
                p.getSku(),
                p.getName(),
                p.getCategory(),
                p.getUnitPrice(),
                p.getQuantity(),
                status
            });
        }
        jTable2.setModel(model);
    }

    private void openAddProductDialog() {
        if (!canManageInventory()) {
            JOptionPane.showMessageDialog(this, "Only Admin and Inventory Manager users can add products.");
            return;
        }

        JTextField skuField = new JTextField();
        JTextField nameField = new JTextField();
        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{
            "Electronics", "Groceries", "Apparel", "Office Supplies", "General"
        });

        String currentFilterCat = category.getSelectedItem() != null
                ? category.getSelectedItem().toString().trim()
                : "";
        if (!currentFilterCat.isEmpty() && !"All".equalsIgnoreCase(currentFilterCat) && !"Item 1".equalsIgnoreCase(currentFilterCat)) {
            boolean found = false;
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                if (currentFilterCat.equalsIgnoreCase(categoryCombo.getItemAt(i))) {
                    categoryCombo.setSelectedIndex(i);
                    found = true;
                    break;
                }
            }
            if (!found) {
                categoryCombo.addItem(currentFilterCat);
                categoryCombo.setSelectedItem(currentFilterCat);
            }
        }

        JTextField priceField = new JTextField("0.0");
        JTextField qtyField = new JTextField("0");
        JTextField reorderField = new JTextField("5");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("SKU:"));
        form.add(skuField);
        form.add(new JLabel("Product Name:"));
        form.add(nameField);
        form.add(new JLabel("Category:"));
        form.add(categoryCombo);
        form.add(new JLabel("Unit Price:"));
        form.add(priceField);
        form.add(new JLabel("Quantity:"));
        form.add(qtyField);
        form.add(new JLabel("Reorder Limit:"));
        form.add(reorderField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String sku = skuField.getText().trim();
            String name = nameField.getText().trim();
            String cat = categoryCombo.getSelectedItem() != null && !categoryCombo.getSelectedItem().toString().trim().isEmpty()
                    ? categoryCombo.getSelectedItem().toString().trim()
                    : "General";
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            int reorder = Integer.parseInt(reorderField.getText().trim());

            if (sku.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "SKU and Product Name are required.");
                return;
            }

            Product newProduct = new Product(currentFirmId, sku, name, cat, price, qty, reorder);
            boolean saved = store.addProduct(newProduct);
            if (!saved) {
                JOptionPane.showMessageDialog(this, "Could not save product. Check for duplicate SKU or database connection.");
                return;
            }

            refreshAllData();
            JOptionPane.showMessageDialog(this, "Product added successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for Price, Quantity, and Reorder Limit.");
        }
    }
    
    private void refreshStaffAndFirm() {
    String[] firmDetails = store.getFirmDetails(currentFirmId);
    jLabel3.setText(firmDetails[0]);
    jLabel9.setText("Firm name: " + firmDetails[1]);
    jLabel11.setText("Contacts: " + firmDetails[2]);
    jLabel12.setText("Addressss: " + firmDetails[3]);
    welcomeLabel.setText(firmDetails[1] + " - " + currentRole);

    DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Name", "Email", "Role", "Status"}, 0
    );
    List<StaffMember> staffList = store.getStaffMembers(currentFirmId);
    for (StaffMember s : staffList) {
        model.addRow(new Object[]{
            s.getFullName(),
            s.getEmail(),
            s.getRole(),
            s.getStatus()
        });
    }
    jTable3.setModel(model);
}


    private void openAddStaffDialog() {
        if (!isAdmin()) { 
            JOptionPane.showMessageDialog(this, "Only Admin users can perform this action."); 
            return; 
        }
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField(InventoryStore.DEFAULT_STAFF_PASSWORD);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{
            "Admin", "Inventory Manager", "Stock Clerk", "Viewer"
        });
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
            "Active", "Inactive"
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Default Password:"));
        form.add(passwordField);
        form.add(new JLabel("Role:"));
        form.add(roleCombo);
        form.add(new JLabel("Status:"));
        form.add(statusCombo);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add Staff", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (password.trim().isEmpty()) {
            password = InventoryStore.DEFAULT_STAFF_PASSWORD;
        }
        String role = roleCombo.getSelectedItem() != null ? roleCombo.getSelectedItem().toString() : "Staff";
        String status = statusCombo.getSelectedItem() != null ? statusCombo.getSelectedItem().toString() : "Active";

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name and Email are required.");
            return;
        }

        boolean added = store.addStaffMember(currentFirmId, name, email, role, status, password, true);
        if (!added) {
            JOptionPane.showMessageDialog(this, "Could not add staff member. Email may already be used or database failed.");
            return;
        }

        refreshStaffAndFirm();
        JOptionPane.showMessageDialog(
                this,
                "Staff added with default password \"" + password + "\". They must update it before accessing the dashboard."
        );
    }

    private void openEditFirmDialog() {
        if (!isAdmin()) { 
            JOptionPane.showMessageDialog(this, "Only Admin users can perform this action."); 
            return; 
        }
        String[] details = store.getFirmDetails(currentFirmId);
        JTextField nameField = new JTextField(details[1]);
        JTextField contactsField = new JTextField(details[2]);
        JTextField addressField = new JTextField(details[3]);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Firm Name:"));
        form.add(nameField);
        form.add(new JLabel("Contacts:"));
        form.add(contactsField);
        form.add(new JLabel("Address:"));
        form.add(addressField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Edit Firm Details (" + currentFirmId + ")", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String updatedName = nameField.getText().trim();
        if (updatedName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Firm Name cannot be empty.");
            return;
        }

        boolean updated = store.updateFirmDetails(
                currentFirmId,
                updatedName,
                contactsField.getText(),
                addressField.getText()
        );
        if (!updated) {
            JOptionPane.showMessageDialog(this, "Could not update firm details.");
            return;
        }

        refreshStaffAndFirm();
        JOptionPane.showMessageDialog(this, "Firm details updated.");
    }
    private void handleSignOut() {
        new LoginPage().setVisible(true);
        this.dispose();
    }
    
    private static class ProductComboItem {
    private final String sku;
    private final String name;
    private final int quantity;

    ProductComboItem(String sku, String name, int quantity) {
        this.sku = sku;
        this.name = name;
        this.quantity = quantity;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return sku + " - " + name + " (" + quantity + ")";
    }
}

private void initStocksPanelControls() {
    jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"IN", "OUT"}));
    jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
        "None", "Cash", "Mobile Money", "Card", "Bank Transfer"
    }));
    jSpinner1.setModel(new javax.swing.SpinnerNumberModel(1, 1, 1000000, 1));
}

private void refreshStocksPanel() {
    javax.swing.DefaultComboBoxModel<String> itemModel = new javax.swing.DefaultComboBoxModel<>();
    List<Product> products = store.filterProducts(currentFirmId, "", "All");
    for (Product p : products) {
        itemModel.addElement(p.getSku() + " - " + p.getName() + " (" + p.getQuantity() + ")");
    }
    jComboBox1.setModel(itemModel);

    DefaultTableModel movementsModel = new DefaultTableModel(
            new Object[]{"Time", "SKU", "Product", "Type"}, 0
    );
    List<StockMovement> movements = store.getRecentMovements(currentFirmId);
    for (StockMovement m : movements) {
        movementsModel.addRow(new Object[]{
            m.getTimestamp(),
            m.getSku(),
            m.getProductName(),
            m.getType()
        });
    }
    jTable4.setModel(movementsModel);
}

private void handleRecordStockMovement() {
    if (!canManageStock()) {
            JOptionPane.showMessageDialog(this, "Only Admin and Stock Clerk users can record stock movements.");
            return;
        }
    Object selected = jComboBox1.getSelectedItem();
    if (selected == null || selected.toString().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please select a product item first.");
        return;
    }

    String selectedText = selected.toString().trim();
    String sku = selectedText.contains(" - ")
            ? selectedText.substring(0, selectedText.indexOf(" - ")).trim()
            : selectedText;

    String type = jComboBox2.getSelectedItem() != null
            ? jComboBox2.getSelectedItem().toString().trim().toUpperCase()
            : "IN";

    int qty;
    try {
        qty = Integer.parseInt(jSpinner1.getValue().toString().trim());
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Please enter a valid quantity.");
        return;
    }

    if (qty <= 0) {
        JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.");
        return;
    }

    String paymentMethod = jComboBox3.getSelectedItem() != null
            ? jComboBox3.getSelectedItem().toString().trim()
            : "None";
    String customer = jTextField1.getText().trim();

    if ("OUT".equalsIgnoreCase(type)) {
        int availableQty = 0;
        List<Product> matches = store.filterProducts(currentFirmId, sku, "All");
        for (Product p : matches) {
            if (sku.equalsIgnoreCase(p.getSku())) {
                availableQty = p.getQuantity();
                break;
            }
        }
        if (qty > availableQty) {
            JOptionPane.showMessageDialog(
                    this,
                    "Insufficient stock for " + sku + ". Available quantity: " + availableQty
            );
            return;
        }
    }

    boolean ok = store.recordStockMovement(currentFirmId, sku, type, qty, paymentMethod, customer);
    if (!ok) {
        JOptionPane.showMessageDialog(this, "Could not record stock movement.");
        return;
    }

    jSpinner1.setValue(1);
    jTextField1.setText("");
    refreshAllData();
    JOptionPane.showMessageDialog(this, "Stock movement (" + type + ") recorded.");
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new java.awt.Panel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        Logoutbtn = new javax.swing.JButton();
        welcomeLabel = new javax.swing.JLabel();
        user = new javax.swing.JLabel();
        stocks = new javax.swing.JLabel();
        mainContentPanel = new javax.swing.JPanel();
        DashboardPanel = new javax.swing.JPanel();
        dashboardL = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        totalL = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lowL = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        stockL = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        ProductsPanel = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        category = new javax.swing.JComboBox<>();
        addProductbtn = new javax.swing.JButton();
        seachbtn = new javax.swing.JButton();
        UserPanel = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        label1 = new java.awt.Label();
        button1 = new java.awt.Button();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        StocksPanel = new javax.swing.JPanel();
        dashboardL1 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel16 = new javax.swing.JLabel();
        jSpinner1 = new javax.swing.JSpinner();
        jLabel17 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jLabel13 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CorpStock App");
        setBackground(new java.awt.Color(0, 70, 67));
        setIconImages(null);
        setResizable(false);

        panel1.setBackground(new java.awt.Color(0, 70, 67));
        panel1.setMinimumSize(new java.awt.Dimension(225, 532));
        panel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panel1MouseClicked(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(240, 237, 229));
        jLabel1.setText("Dashboard");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(240, 237, 229));
        jLabel2.setText("Products");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });

        Logoutbtn.setBackground(new java.awt.Color(240, 237, 229));
        Logoutbtn.setForeground(new java.awt.Color(0, 70, 67));
        Logoutbtn.setText("Sign Out");
        Logoutbtn.addActionListener(this::LogoutbtnActionPerformed);

        welcomeLabel.setForeground(new java.awt.Color(240, 237, 229));
        welcomeLabel.setText("Welcome Company name");

        user.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        user.setForeground(new java.awt.Color(240, 237, 229));
        user.setText("User Mgmt");
        user.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userMouseClicked(evt);
            }
        });

        stocks.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        stocks.setForeground(new java.awt.Color(240, 237, 229));
        stocks.setText("Stocks Op");
        stocks.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                stocksMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(user)
                    .addComponent(welcomeLabel)
                    .addComponent(Logoutbtn)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(stocks))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(66, 66, 66)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(stocks)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(user)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(welcomeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Logoutbtn)
                .addGap(56, 56, 56))
        );

        mainContentPanel.setBackground(new java.awt.Color(0, 70, 67));
        mainContentPanel.setLayout(new java.awt.CardLayout());

        DashboardPanel.setBackground(new java.awt.Color(255, 255, 255));

        dashboardL.setBackground(new java.awt.Color(0, 70, 67));
        dashboardL.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        dashboardL.setForeground(new java.awt.Color(0, 70, 67));
        dashboardL.setText("Dashboard");

        jPanel1.setBackground(new java.awt.Color(0, 70, 67));
        jPanel1.setMinimumSize(new java.awt.Dimension(173, 99));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(240, 237, 229));
        jLabel6.setText("Total products");

        totalL.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        totalL.setForeground(new java.awt.Color(240, 237, 229));
        totalL.setText("0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(totalL)
                .addGap(18, 18, 18))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(72, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(totalL)
                .addGap(23, 23, 23))
        );

        jPanel3.setBackground(new java.awt.Color(0, 70, 67));
        jPanel3.setMinimumSize(new java.awt.Dimension(173, 99));
        jPanel3.setPreferredSize(new java.awt.Dimension(173, 99));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(240, 237, 229));
        jLabel10.setText("Low Stock");

        lowL.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lowL.setForeground(new java.awt.Color(240, 237, 229));
        lowL.setText("15");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lowL)
                .addGap(19, 19, 19))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addContainerGap(99, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lowL)
                .addGap(15, 15, 15))
        );

        jPanel4.setBackground(new java.awt.Color(0, 70, 67));
        jPanel4.setMinimumSize(new java.awt.Dimension(173, 99));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(240, 237, 229));
        jLabel8.setText("Stock value");

        stockL.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        stockL.setForeground(new java.awt.Color(240, 237, 229));
        stockL.setText("0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(stockL)
                .addGap(24, 24, 24))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(stockL)
                .addGap(23, 23, 23))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Recent Transactions");

        javax.swing.GroupLayout DashboardPanelLayout = new javax.swing.GroupLayout(DashboardPanel);
        DashboardPanel.setLayout(DashboardPanelLayout);
        DashboardPanelLayout.setHorizontalGroup(
            DashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DashboardPanelLayout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(DashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(DashboardPanelLayout.createSequentialGroup()
                        .addGroup(DashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dashboardL, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(288, Short.MAX_VALUE))
                    .addGroup(DashboardPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37))))
        );
        DashboardPanelLayout.setVerticalGroup(
            DashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DashboardPanelLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(dashboardL, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addGroup(DashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(64, 64, 64))
        );

        mainContentPanel.add(DashboardPanel, "card2");

        ProductsPanel.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setBackground(new java.awt.Color(0, 70, 67));
        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 70, 67));
        jLabel4.setText("Products Page");

        search.addActionListener(this::searchActionPerformed);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable2);

        category.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Electronics", "Groceries", "Apparel", "Office Supplies" }));
        category.addActionListener(this::categoryActionPerformed);

        addProductbtn.setBackground(new java.awt.Color(0, 70, 67));
        addProductbtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        addProductbtn.setForeground(new java.awt.Color(240, 237, 229));
        addProductbtn.setText("ADD");
        addProductbtn.addActionListener(this::addProductbtnActionPerformed);

        seachbtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        seachbtn.setText("Search");
        seachbtn.addActionListener(this::seachbtnActionPerformed);

        javax.swing.GroupLayout ProductsPanelLayout = new javax.swing.GroupLayout(ProductsPanel);
        ProductsPanel.setLayout(ProductsPanelLayout);
        ProductsPanelLayout.setHorizontalGroup(
            ProductsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ProductsPanelLayout.createSequentialGroup()
                .addGroup(ProductsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(ProductsPanelLayout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(ProductsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addGroup(ProductsPanelLayout.createSequentialGroup()
                                .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(seachbtn)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(category, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(addProductbtn))
                    .addGroup(ProductsPanelLayout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 598, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        ProductsPanelLayout.setVerticalGroup(
            ProductsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ProductsPanelLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel4)
                .addGap(39, 39, 39)
                .addGroup(ProductsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(category, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addProductbtn)
                    .addComponent(seachbtn))
                .addGap(42, 42, 42)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 253, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mainContentPanel.add(ProductsPanel, "card3");

        UserPanel.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setBackground(new java.awt.Color(0, 70, 67));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 70, 67));
        jLabel7.setText("User Management");

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable3);

        label1.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        label1.setText("Users");

        button1.setLabel("ADD STAFF");
        button1.addActionListener(this::button1ActionPerformed);

        jLabel3.setText("FIRM ID");

        jLabel9.setText("Firm name:");

        jLabel11.setText("Contacts:");

        jLabel12.setText("Addresss:");

        jButton1.setText("EDIT");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGap(23, 23, 23)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel12)
                                .addComponent(jLabel11)
                                .addComponent(jLabel9)))
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGap(67, 67, 67)
                            .addComponent(jButton1)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(16, 16, 16)))
                .addContainerGap(77, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(jLabel9)
                .addGap(18, 18, 18)
                .addComponent(jLabel11)
                .addGap(18, 18, 18)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1)
                .addGap(31, 31, 31))
        );

        javax.swing.GroupLayout UserPanelLayout = new javax.swing.GroupLayout(UserPanel);
        UserPanel.setLayout(UserPanelLayout);
        UserPanelLayout.setHorizontalGroup(
            UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(UserPanelLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addGroup(UserPanelLayout.createSequentialGroup()
                        .addGroup(UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(UserPanelLayout.createSequentialGroup()
                                .addComponent(label1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(button1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(27, 27, 27)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        UserPanelLayout.setVerticalGroup(
            UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, UserPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel7)
                .addGap(46, 46, 46)
                .addGroup(UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, UserPanelLayout.createSequentialGroup()
                        .addGroup(UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(label1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(button1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, UserPanelLayout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(63, 63, 63)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mainContentPanel.add(UserPanel, "card4");

        StocksPanel.setBackground(new java.awt.Color(255, 255, 255));

        dashboardL1.setBackground(new java.awt.Color(0, 70, 67));
        dashboardL1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        dashboardL1.setForeground(new java.awt.Color(0, 70, 67));
        dashboardL1.setText("Stock Operations");

        jPanel5.setBackground(new java.awt.Color(234, 234, 234));

        jLabel14.setText("Item");

        jLabel15.setText("Type");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "IN", "OUT" }));

        jLabel16.setText("Quantity");

        jLabel17.setText("Payment method (Optional");

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        jComboBox3.addActionListener(this::jComboBox3ActionPerformed);

        jLabel18.setText("Customer (optional)");

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jButton2.setText("Record");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel19.setText("Record Stock movements");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel16)
                        .addGap(45, 45, 45))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel18)
                            .addComponent(jLabel17))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jTextField1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel5Layout.createSequentialGroup()
                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(12, Short.MAX_VALUE))))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(jButton2)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel19)
                    .addGap(20, 20, 20)))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel16)
                    .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jButton2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel5Layout.createSequentialGroup()
                    .addGap(30, 30, 30)
                    .addComponent(jLabel19)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(jTable4);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("Recent movements");

        javax.swing.GroupLayout StocksPanelLayout = new javax.swing.GroupLayout(StocksPanel);
        StocksPanel.setLayout(StocksPanelLayout);
        StocksPanelLayout.setHorizontalGroup(
            StocksPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(StocksPanelLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(StocksPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(dashboardL1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(StocksPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        StocksPanelLayout.setVerticalGroup(
            StocksPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(StocksPanelLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(dashboardL1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(StocksPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(StocksPanelLayout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mainContentPanel.add(StocksPanel, "card5");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(mainContentPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 777, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainContentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        setActiveNav(jLabel1);
        refreshDashboard();
        CardLayout card = (CardLayout) mainContentPanel.getLayout();
        card.show(mainContentPanel, "dashboardPanel");// TODO add your handling code here:
    }//GEN-LAST:event_jLabel1MouseClicked

    private void panel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_panel1MouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        setActiveNav(jLabel2);
        refreshProductsTable();
        CardLayout card = (CardLayout) mainContentPanel.getLayout();
        card.show(mainContentPanel, "productsPanel");// TODO add your handling code here:
    }//GEN-LAST:event_jLabel2MouseClicked

    private void searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchActionPerformed
        refreshProductsTable();// TODO add your handling code here:
    }//GEN-LAST:event_searchActionPerformed

    private void addProductbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addProductbtnActionPerformed
        openAddProductDialog();// TODO add your handling code here:
    }//GEN-LAST:event_addProductbtnActionPerformed

    private void seachbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_seachbtnActionPerformed
        refreshProductsTable();// TODO add your handling code here:
    }//GEN-LAST:event_seachbtnActionPerformed

    private void categoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_categoryActionPerformed
        refreshProductsTable();// TODO add your handling code here:
    }//GEN-LAST:event_categoryActionPerformed

    private void LogoutbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutbtnActionPerformed
        handleSignOut();// TODO add your handling code here:
    }//GEN-LAST:event_LogoutbtnActionPerformed

    private void userMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userMouseClicked
        setActiveNav(user);
        CardLayout card = (CardLayout) mainContentPanel.getLayout();
        card.show(mainContentPanel, "userPanel");// TODO add your handling code here:
    }//GEN-LAST:event_userMouseClicked

    private void button1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button1ActionPerformed
        openAddStaffDialog();// TODO add your handling code here:
    }//GEN-LAST:event_button1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
       openEditFirmDialog(); // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void stocksMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_stocksMouseClicked
        showStocksOperations();
        setActiveNav(stocks);
        CardLayout card = (CardLayout) mainContentPanel.getLayout();
        card.show(mainContentPanel, "stocksPanel");// TODO add your handling code here:
    }//GEN-LAST:event_stocksMouseClicked

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox3ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        handleRecordStockMovement();// TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Dashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel DashboardPanel;
    private javax.swing.JButton Logoutbtn;
    private javax.swing.JPanel ProductsPanel;
    private javax.swing.JPanel StocksPanel;
    private javax.swing.JPanel UserPanel;
    private javax.swing.JButton addProductbtn;
    private java.awt.Button button1;
    private javax.swing.JComboBox<String> category;
    private javax.swing.JLabel dashboardL;
    private javax.swing.JLabel dashboardL1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTextField jTextField1;
    private java.awt.Label label1;
    private javax.swing.JLabel lowL;
    private javax.swing.JPanel mainContentPanel;
    private java.awt.Panel panel1;
    private javax.swing.JButton seachbtn;
    private javax.swing.JTextField search;
    private javax.swing.JLabel stockL;
    private javax.swing.JLabel stocks;
    private javax.swing.JLabel totalL;
    private javax.swing.JLabel user;
    private javax.swing.JLabel welcomeLabel;
    // End of variables declaration//GEN-END:variables
}
