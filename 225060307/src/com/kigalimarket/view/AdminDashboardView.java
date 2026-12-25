package com.kigalimarket.view;

import com.kigalimarket.dao.PriceRecordDAO.PriceChangeRow;
import com.kigalimarket.model.Market;
import com.kigalimarket.model.PriceRecord;
import com.kigalimarket.model.Product;
import com.kigalimarket.model.User;
import com.kigalimarket.util.FormatUtil;
import com.kigalimarket.util.UiTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardView extends JFrame {

    private final JLabel statsLabel;
    private final JButton logoutButton;
    private final JButton refreshAllButton;

    // Markets tab
    private final JTextField marketNameField;
    private final JTextField marketLocationField;
    private final JButton addMarketButton;
    private final JButton updateMarketButton;
    private final JButton deleteMarketButton;
    private final JButton clearMarketButton;
    private final DefaultTableModel marketsTableModel;
    private final JTable marketsTable;
    private Integer selectedMarketId = null;

    // Products tab
    private final JTextField productNameField;
    private final JComboBox<String> productCategoryCombo;
    private final JComboBox<String> productUnitCombo;
    private final JButton addProductButton;
    private final JButton updateProductButton;
    private final JButton deleteProductButton;
    private final JButton clearProductButton;
    private final DefaultTableModel productsTableModel;
    private final JTable productsTable;
    private Integer selectedProductId = null;

    // Prices tab
    private final JComboBox<Market> priceMarketCombo;
    private final JComboBox<Product> priceProductCombo;
    private final JTextField priceAmountField;
    private final JTextField priceDateField;
    private final JButton addPriceButton;
    private final JButton updatePriceButton;
    private final JButton deletePriceButton;
    private final JButton clearPriceButton;
    private final JComboBox<String> filterMarketCombo;
    private final JTextField filterDateField;
    private final JTextField filterKeywordField;
    private final JButton applyPriceFilterButton;
    private final JButton resetPriceFilterButton;
    private final DefaultTableModel pricesTableModel;
    private final JTable pricesTable;
    private Integer selectedRecordId = null;
    private List<Market> cachedMarkets = List.of();
    private List<Product> cachedProducts = List.of();

    // Reports tab
    private final JTextField reportStartDateField;
    private final JTextField reportEndDateField;
    private final JButton generateReportButton;
    private final DefaultTableModel cheapestReportModel;
    private final DefaultTableModel expensiveReportModel;
    private final DefaultTableModel changesReportModel;

    public AdminDashboardView(User currentUser) {
        setTitle("Smart Local Market Price Tracker — Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        // Header components
        statsLabel = new JLabel("Markets: 0  |  Products: 0  |  Price Records: 0");
        statsLabel.setFont(UiTheme.FONT_BODY_BOLD);
        statsLabel.setForeground(UiTheme.PRIMARY_DARK);
        refreshAllButton = UiTheme.createSecondaryButton("Refresh Data");
        logoutButton = UiTheme.createSecondaryButton("Logout");

        // Markets components
        marketNameField = UiTheme.createTextField(22);
        marketLocationField = UiTheme.createTextField(22);
        addMarketButton = UiTheme.createPrimaryButton("Add Market");
        updateMarketButton = UiTheme.createSecondaryButton("Update");
        deleteMarketButton = UiTheme.createDangerButton("Delete");
        clearMarketButton = UiTheme.createSecondaryButton("Clear");
        marketsTableModel = createReadOnlyModel("ID", "Market Name", "Location");
        marketsTable = createStyledSingleSelectTable(marketsTableModel);

        // Products components
        productNameField = UiTheme.createTextField(22);
        productCategoryCombo = new JComboBox<>(new String[]{
            "Vegetables", "Grains", "Fruits", "Oils", "Legumes",
            "Tubers", "Dairy & Eggs", "Meat & Fish", "Beverages", "Other"
        });
        productCategoryCombo.setEditable(true);
        productUnitCombo = new JComboBox<>(new String[]{
            "kg", "litre", "piece", "bundle", "bag", "tray", "packet"
        });
        productUnitCombo.setEditable(true);
        addProductButton = UiTheme.createPrimaryButton("Add Product");
        updateProductButton = UiTheme.createSecondaryButton("Update");
        deleteProductButton = UiTheme.createDangerButton("Delete");
        clearProductButton = UiTheme.createSecondaryButton("Clear");
        productsTableModel = createReadOnlyModel("ID", "Product Name", "Category", "Unit");
        productsTable = createStyledSingleSelectTable(productsTableModel);

        // Prices components
        priceMarketCombo = new JComboBox<>();
        priceProductCombo = new JComboBox<>();
        priceAmountField = UiTheme.createTextField(16);
        priceDateField = UiTheme.createTextField(16);
        priceDateField.setText(FormatUtil.today());
        addPriceButton = UiTheme.createPrimaryButton("Save Price");
        updatePriceButton = UiTheme.createSecondaryButton("Update");
        deletePriceButton = UiTheme.createDangerButton("Delete");
        clearPriceButton = UiTheme.createSecondaryButton("Clear");
        filterMarketCombo = new JComboBox<>();
        filterDateField = UiTheme.createTextField(10);
        filterKeywordField = UiTheme.createTextField(14);
        applyPriceFilterButton = UiTheme.createPrimaryButton("Filter");
        resetPriceFilterButton = UiTheme.createSecondaryButton("Reset");
        pricesTableModel = createReadOnlyModel("ID", "Product", "Unit", "Market", "Price (RWF)", "Date");
        pricesTable = createStyledSingleSelectTable(pricesTableModel);

        // Reports components
        reportStartDateField = UiTheme.createTextField(10);
        reportStartDateField.setText(LocalDate.now().minusDays(30).toString());
        reportEndDateField = UiTheme.createTextField(10);
        reportEndDateField.setText(FormatUtil.today());
        generateReportButton = UiTheme.createPrimaryButton("Generate Report");
        cheapestReportModel = createReadOnlyModel("Product", "Unit", "Market", "Latest Price (RWF)", "Date");
        expensiveReportModel = createReadOnlyModel("Product", "Unit", "Market", "Latest Price (RWF)", "Date");
        changesReportModel = createReadOnlyModel("Product", "Market", "Start Price", "End Price", "Change (RWF)", "Change %");

        // Layout
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);

        root.add(buildHeader(currentUser), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UiTheme.BACKGROUND);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));
        tabs.addTab("  Manage Markets  ", buildMarketsTab());
        tabs.addTab("  Manage Products  ", buildProductsTab());
        tabs.addTab("  Record & Update Prices  ", buildPricesTab());
        tabs.addTab("  Reports  ", buildReportsTab());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        wireTableRowSelection();
    }

    private JPanel buildHeader(User currentUser) {
        JPanel wrapper = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiTheme.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Smart Local Market Price Tracker — Admin Panel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Manage Kigali markets, commodities, daily RWF prices, and reports");
        subtitle.setFont(UiTheme.FONT_SMALL);
        subtitle.setForeground(new Color(209, 250, 229));
        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JLabel userLabel = new JLabel("Signed in: " + currentUser.getUsername() + " (ADMIN)");
        userLabel.setFont(UiTheme.FONT_BODY_BOLD);
        userLabel.setForeground(Color.WHITE);
        actions.add(userLabel);
        actions.add(logoutButton);

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        JPanel statsBar = new JPanel(new BorderLayout());
        statsBar.setBackground(UiTheme.SURFACE);
        statsBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        statsBar.add(statsLabel, BorderLayout.WEST);
        statsBar.add(refreshAllButton, BorderLayout.EAST);

        wrapper.add(topBar, BorderLayout.NORTH);
        wrapper.add(statsBar, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildMarketsTab() {
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(UiTheme.SURFACE);
        formCard.setBorder(UiTheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel title = new JLabel("Market Details");
        title.setFont(UiTheme.FONT_SUBTITLE);
        title.setForeground(UiTheme.PRIMARY);
        gbc.gridy = 0;
        formCard.add(title, gbc);

        gbc.gridy = 1;
        formCard.add(UiTheme.createFieldLabel("Market Name (e.g., Kimironko Market)"), gbc);
        gbc.gridy = 2;
        formCard.add(marketNameField, gbc);

        gbc.gridy = 3;
        formCard.add(UiTheme.createFieldLabel("Location (e.g., Gasabo, Kigali)"), gbc);
        gbc.gridy = 4;
        formCard.add(marketLocationField, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.add(addMarketButton);
        btnPanel.add(updateMarketButton);
        btnPanel.add(deleteMarketButton);
        btnPanel.add(clearMarketButton);

        gbc.gridy = 5;
        gbc.insets = new Insets(16, 6, 6, 6);
        formCard.add(btnPanel, gbc);

        JLabel tip = new JLabel("<html>Tip: Click any row in the table to load it for editing or deletion.</html>");
        tip.setFont(UiTheme.FONT_SMALL);
        tip.setForeground(UiTheme.TEXT_SECONDARY);
        gbc.gridy = 6;
        gbc.insets = new Insets(12, 6, 6, 6);
        formCard.add(tip, gbc);

        gbc.gridy = 7;
        gbc.weighty = 1.0;
        formCard.add(new JPanel() {{ setOpaque(false); }}, gbc);

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(UiTheme.SURFACE);
        tableCard.setBorder(UiTheme.cardBorder());
        JLabel tableTitle = new JLabel("Registered Markets");
        tableTitle.setFont(UiTheme.FONT_SUBTITLE);
        tableTitle.setForeground(UiTheme.TEXT_PRIMARY);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(marketsTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        formCard.setPreferredSize(new Dimension(340, 0));
        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildProductsTab() {
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(UiTheme.SURFACE);
        formCard.setBorder(UiTheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel title = new JLabel("Commodity / Product Details");
        title.setFont(UiTheme.FONT_SUBTITLE);
        title.setForeground(UiTheme.PRIMARY);
        gbc.gridy = 0;
        formCard.add(title, gbc);

        gbc.gridy = 1;
        formCard.add(UiTheme.createFieldLabel("Product Name (e.g., Tomatoes)"), gbc);
        gbc.gridy = 2;
        formCard.add(productNameField, gbc);

        gbc.gridy = 3;
        formCard.add(UiTheme.createFieldLabel("Category"), gbc);
        gbc.gridy = 4;
        productCategoryCombo.setPreferredSize(new Dimension(200, 34));
        formCard.add(productCategoryCombo, gbc);

        gbc.gridy = 5;
        formCard.add(UiTheme.createFieldLabel("Unit (e.g., kg, litre, piece)"), gbc);
        gbc.gridy = 6;
        productUnitCombo.setPreferredSize(new Dimension(200, 34));
        formCard.add(productUnitCombo, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.add(addProductButton);
        btnPanel.add(updateProductButton);
        btnPanel.add(deleteProductButton);
        btnPanel.add(clearProductButton);

        gbc.gridy = 7;
        gbc.insets = new Insets(16, 6, 6, 6);
        formCard.add(btnPanel, gbc);

        JLabel tip = new JLabel("<html>Tip: You can pick a preset category/unit or type your own.</html>");
        tip.setFont(UiTheme.FONT_SMALL);
        tip.setForeground(UiTheme.TEXT_SECONDARY);
        gbc.gridy = 8;
        gbc.insets = new Insets(12, 6, 6, 6);
        formCard.add(tip, gbc);

        gbc.gridy = 9;
        gbc.weighty = 1.0;
        formCard.add(new JPanel() {{ setOpaque(false); }}, gbc);

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(UiTheme.SURFACE);
        tableCard.setBorder(UiTheme.cardBorder());
        JLabel tableTitle = new JLabel("Registered Commodities");
        tableTitle.setFont(UiTheme.FONT_SUBTITLE);
        tableTitle.setForeground(UiTheme.TEXT_PRIMARY);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(productsTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        formCard.setPreferredSize(new Dimension(340, 0));
        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPricesTab() {
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(UiTheme.SURFACE);
        formCard.setBorder(UiTheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel title = new JLabel("Record / Update Price");
        title.setFont(UiTheme.FONT_SUBTITLE);
        title.setForeground(UiTheme.PRIMARY);
        gbc.gridy = 0;
        formCard.add(title, gbc);

        gbc.gridy = 1;
        formCard.add(UiTheme.createFieldLabel("Select Market"), gbc);
        gbc.gridy = 2;
        priceMarketCombo.setPreferredSize(new Dimension(200, 34));
        formCard.add(priceMarketCombo, gbc);

        gbc.gridy = 3;
        formCard.add(UiTheme.createFieldLabel("Select Product"), gbc);
        gbc.gridy = 4;
        priceProductCombo.setPreferredSize(new Dimension(200, 34));
        formCard.add(priceProductCombo, gbc);

        gbc.gridy = 5;
        formCard.add(UiTheme.createFieldLabel("Price (RWF)"), gbc);
        gbc.gridy = 6;
        formCard.add(priceAmountField, gbc);

        gbc.gridy = 7;
        formCard.add(UiTheme.createFieldLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridy = 8;
        formCard.add(priceDateField, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.add(addPriceButton);
        btnPanel.add(updatePriceButton);
        btnPanel.add(deletePriceButton);
        btnPanel.add(clearPriceButton);

        gbc.gridy = 9;
        gbc.insets = new Insets(16, 6, 6, 6);
        formCard.add(btnPanel, gbc);

        gbc.gridy = 10;
        gbc.weighty = 1.0;
        formCard.add(new JPanel() {{ setOpaque(false); }}, gbc);

        // Right side: filter bar + table
        JPanel tableCard = new JPanel(new BorderLayout(0, 10));
        tableCard.setBackground(UiTheme.SURFACE);
        tableCard.setBorder(UiTheme.cardBorder());

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Market:"));
        filterMarketCombo.setPreferredSize(new Dimension(160, 30));
        filterBar.add(filterMarketCombo);
        filterBar.add(new JLabel("Date:"));
        filterBar.add(filterDateField);
        filterBar.add(new JLabel("Search:"));
        filterBar.add(filterKeywordField);
        filterBar.add(applyPriceFilterButton);
        filterBar.add(resetPriceFilterButton);

        tableCard.add(filterBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(pricesTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        formCard.setPreferredSize(new Dimension(340, 0));
        panel.add(formCard, BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.setBackground(UiTheme.SURFACE);
        controls.setBorder(UiTheme.cardBorder());
        controls.add(UiTheme.createFieldLabel("Price Change Period  —  From:"));
        controls.add(reportStartDateField);
        controls.add(UiTheme.createFieldLabel("To:"));
        controls.add(reportEndDateField);
        controls.add(generateReportButton);

        JTable cheapestTable = createStyledSingleSelectTable(cheapestReportModel);
        JTable expensiveTable = createStyledSingleSelectTable(expensiveReportModel);
        JTable changesTable = createStyledSingleSelectTable(changesReportModel);

        JPanel topRow = new JPanel(new GridLayout(1, 2, 12, 0));
        topRow.setOpaque(false);
        topRow.add(wrapReportCard("Cheapest Latest Items", cheapestTable));
        topRow.add(wrapReportCard("Most Expensive Latest Items", expensiveTable));

        JPanel bottomRow = wrapReportCard("Biggest Price Changes in Selected Period", changesTable);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topRow, bottomRow);
        split.setResizeWeight(0.5);
        split.setDividerSize(8);
        split.setBorder(null);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel wrapReportCard(String titleText, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(UiTheme.cardBorder());
        JLabel title = new JLabel(titleText);
        title.setFont(UiTheme.FONT_SUBTITLE);
        title.setForeground(UiTheme.PRIMARY);
        card.add(title, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledSingleSelectTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        return table;
    }

    private void wireTableRowSelection() {
        marketsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && marketsTable.getSelectedRow() >= 0) {
                int modelRow = marketsTable.convertRowIndexToModel(marketsTable.getSelectedRow());
                selectedMarketId = Integer.parseInt(marketsTableModel.getValueAt(modelRow, 0).toString());
                marketNameField.setText(marketsTableModel.getValueAt(modelRow, 1).toString());
                marketLocationField.setText(marketsTableModel.getValueAt(modelRow, 2).toString());
            }
        });

        productsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && productsTable.getSelectedRow() >= 0) {
                int modelRow = productsTable.convertRowIndexToModel(productsTable.getSelectedRow());
                selectedProductId = Integer.parseInt(productsTableModel.getValueAt(modelRow, 0).toString());
                productNameField.setText(productsTableModel.getValueAt(modelRow, 1).toString());
                productCategoryCombo.setSelectedItem(productsTableModel.getValueAt(modelRow, 2).toString());
                productUnitCombo.setSelectedItem(productsTableModel.getValueAt(modelRow, 3).toString());
            }
        });

        pricesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && pricesTable.getSelectedRow() >= 0) {
                int modelRow = pricesTable.convertRowIndexToModel(pricesTable.getSelectedRow());
                selectedRecordId = Integer.parseInt(pricesTableModel.getValueAt(modelRow, 0).toString());
                String productName = pricesTableModel.getValueAt(modelRow, 1).toString();
                String unit = pricesTableModel.getValueAt(modelRow, 2).toString();
                String marketName = pricesTableModel.getValueAt(modelRow, 3).toString();
                String priceStr = pricesTableModel.getValueAt(modelRow, 4).toString().replace(",", "").replace(" RWF", "").trim();
                String dateStr = pricesTableModel.getValueAt(modelRow, 5).toString();

                selectMarketByName(marketName);
                selectProductByNameAndUnit(productName, unit);
                priceAmountField.setText(priceStr);
                priceDateField.setText(dateStr);
            }
        });
    }

    private void selectMarketByName(String marketName) {
        for (int i = 0; i < priceMarketCombo.getItemCount(); i++) {
            Market m = priceMarketCombo.getItemAt(i);
            if (m != null && m.getName().equalsIgnoreCase(marketName)) {
                priceMarketCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectProductByNameAndUnit(String productName, String unit) {
        for (int i = 0; i < priceProductCombo.getItemCount(); i++) {
            Product p = priceProductCombo.getItemAt(i);
            if (p != null && p.getName().equalsIgnoreCase(productName) && p.getUnit().equalsIgnoreCase(unit)) {
                priceProductCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    // ---- Listener registrations ----
    public void addLogoutListener(ActionListener l) { logoutButton.addActionListener(l); }
    public void addRefreshAllListener(ActionListener l) { refreshAllButton.addActionListener(l); }
    public void addAddMarketListener(ActionListener l) { addMarketButton.addActionListener(l); }
    public void addUpdateMarketListener(ActionListener l) { updateMarketButton.addActionListener(l); }
    public void addDeleteMarketListener(ActionListener l) { deleteMarketButton.addActionListener(l); }
    public void addClearMarketListener(ActionListener l) { clearMarketButton.addActionListener(l); }

    public void addAddProductListener(ActionListener l) { addProductButton.addActionListener(l); }
    public void addUpdateProductListener(ActionListener l) { updateProductButton.addActionListener(l); }
    public void addDeleteProductListener(ActionListener l) { deleteProductButton.addActionListener(l); }
    public void addClearProductListener(ActionListener l) { clearProductButton.addActionListener(l); }

    public void addAddPriceListener(ActionListener l) { addPriceButton.addActionListener(l); }
    public void addUpdatePriceListener(ActionListener l) { updatePriceButton.addActionListener(l); }
    public void addDeletePriceListener(ActionListener l) { deletePriceButton.addActionListener(l); }
    public void addClearPriceListener(ActionListener l) { clearPriceButton.addActionListener(l); }
    public void addApplyPriceFilterListener(ActionListener l) { applyPriceFilterButton.addActionListener(l); }
    public void addResetPriceFilterListener(ActionListener l) { resetPriceFilterButton.addActionListener(l); }

    public void addGenerateReportListener(ActionListener l) { generateReportButton.addActionListener(l); }

    // ---- Data setters ----
    public void updateStats(int marketCount, int productCount, int priceCount) {
        statsLabel.setText("Markets: " + marketCount + "   |   Products: " + productCount + "   |   Price Records: " + priceCount);
    }

    public void setMarkets(List<Market> markets) {
        this.cachedMarkets = markets;
        marketsTableModel.setRowCount(0);
        priceMarketCombo.removeAllItems();
        String previousFilter = filterMarketCombo.getSelectedItem() == null ? "All Markets" : filterMarketCombo.getSelectedItem().toString();
        filterMarketCombo.removeAllItems();
        filterMarketCombo.addItem("All Markets");

        for (Market m : markets) {
            marketsTableModel.addRow(new Object[]{m.getMarketId(), m.getName(), m.getLocation()});
            priceMarketCombo.addItem(m);
            filterMarketCombo.addItem(m.getName());
        }
        filterMarketCombo.setSelectedItem(previousFilter);
    }

    public void setProducts(List<Product> products) {
        this.cachedProducts = products;
        productsTableModel.setRowCount(0);
        priceProductCombo.removeAllItems();

        for (Product p : products) {
            productsTableModel.addRow(new Object[]{p.getProductId(), p.getName(), p.getCategory(), p.getUnit()});
            priceProductCombo.addItem(p);
        }
    }

    public void setPriceRecords(List<PriceRecord> records) {
        pricesTableModel.setRowCount(0);
        for (PriceRecord r : records) {
            pricesTableModel.addRow(new Object[]{
                r.getRecordId(),
                r.getProductName(),
                r.getProductUnit(),
                r.getMarketName(),
                FormatUtil.formatNumber(r.getPrice()),
                r.getRecordedDate()
            });
        }
    }

    public void setReportData(List<PriceRecord> cheapest, List<PriceRecord> expensive, List<PriceChangeRow> changes) {
        cheapestReportModel.setRowCount(0);
        for (PriceRecord r : cheapest) {
            cheapestReportModel.addRow(new Object[]{
                r.getProductName(), r.getProductUnit(), r.getMarketName(),
                FormatUtil.formatRwf(r.getPrice()), r.getRecordedDate()
            });
        }

        expensiveReportModel.setRowCount(0);
        for (PriceRecord r : expensive) {
            expensiveReportModel.addRow(new Object[]{
                r.getProductName(), r.getProductUnit(), r.getMarketName(),
                FormatUtil.formatRwf(r.getPrice()), r.getRecordedDate()
            });
        }

        changesReportModel.setRowCount(0);
        for (PriceChangeRow c : changes) {
            String diffText = (c.getDifference() > 0 ? "+" : "") + FormatUtil.formatNumber(c.getDifference());
            String pctText = String.format("%+.1f%%", c.getPercentChange());
            changesReportModel.addRow(new Object[]{
                c.getProductName() + " (" + c.getProductUnit() + ")",
                c.getMarketName(),
                FormatUtil.formatRwf(c.getStartPrice()),
                FormatUtil.formatRwf(c.getEndPrice()),
                diffText,
                pctText
            });
        }
    }

    // ---- Form getters ----
    public Integer getSelectedMarketId() { return selectedMarketId; }
    public String getMarketNameInput() { return marketNameField.getText(); }
    public String getMarketLocationInput() { return marketLocationField.getText(); }

    public Integer getSelectedProductId() { return selectedProductId; }
    public String getProductNameInput() { return productNameField.getText(); }
    public String getProductCategoryInput() {
        Object val = productCategoryCombo.getEditor().getItem();
        return val == null ? "" : val.toString();
    }
    public String getProductUnitInput() {
        Object val = productUnitCombo.getEditor().getItem();
        return val == null ? "" : val.toString();
    }

    public Integer getSelectedRecordId() { return selectedRecordId; }
    public Market getSelectedPriceMarket() { return (Market) priceMarketCombo.getSelectedItem(); }
    public Product getSelectedPriceProduct() { return (Product) priceProductCombo.getSelectedItem(); }
    public String getPriceAmountInput() { return priceAmountField.getText(); }
    public String getPriceDateInput() { return priceDateField.getText(); }

    public Integer getFilterMarketId() {
        Object selected = filterMarketCombo.getSelectedItem();
        if (selected == null || "All Markets".equals(selected.toString())) {
            return null;
        }
        for (Market m : cachedMarkets) {
            if (m.getName().equalsIgnoreCase(selected.toString())) {
                return m.getMarketId();
            }
        }
        return null;
    }

    public String getFilterDateInput() { return filterDateField.getText(); }
    public String getFilterKeywordInput() { return filterKeywordField.getText(); }
    public String getReportStartDateInput() { return reportStartDateField.getText(); }
    public String getReportEndDateInput() { return reportEndDateField.getText(); }

    public void clearMarketForm() {
        selectedMarketId = null;
        marketNameField.setText("");
        marketLocationField.setText("");
        marketsTable.clearSelection();
    }

    public void clearProductForm() {
        selectedProductId = null;
        productNameField.setText("");
        productCategoryCombo.setSelectedIndex(0);
        productUnitCombo.setSelectedIndex(0);
        productsTable.clearSelection();
    }

    public void clearPriceForm() {
        selectedRecordId = null;
        priceAmountField.setText("");
        priceDateField.setText(FormatUtil.today());
        pricesTable.clearSelection();
    }

    public void clearPriceFilters() {
        filterMarketCombo.setSelectedIndex(0);
        filterDateField.setText("");
        filterKeywordField.setText("");
    }

    public boolean hasMarketsAndProducts() {
        return !cachedMarkets.isEmpty() && !cachedProducts.isEmpty();
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input / Database Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmDelete(String itemDescription) {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + itemDescription + "?\nRelated records may also be removed.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return result == JOptionPane.YES_OPTION;
    }
}