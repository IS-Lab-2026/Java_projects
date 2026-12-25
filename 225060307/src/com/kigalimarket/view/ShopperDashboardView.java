package com.kigalimarket.view;

import com.kigalimarket.dao.PriceRecordDAO.PriceChangeRow;
import com.kigalimarket.model.Market;
import com.kigalimarket.model.PriceRecord;
import com.kigalimarket.model.Product;
import com.kigalimarket.model.ShoppingItem;
import com.kigalimarket.model.User;
import com.kigalimarket.util.FormatUtil;
import com.kigalimarket.util.UiTheme;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ShopperDashboardView extends JFrame {

    private final JButton refreshButton;
    private final JButton logoutButton;

    // Tab 1: Search & Compare Prices
    private final JTextField searchField;
    private final JComboBox<String> categoryFilterCombo;
    private final JButton searchButton;
    private final JButton resetSearchButton;
    private final DefaultTableModel productsTableModel;
    private final JTable productsTable;
    private final JLabel compareTitleLabel;
    private final JLabel cheapestBannerLabel;
    private final DefaultTableModel compareTableModel;
    private final JTable compareTable;
    private Integer selectedCompareProductId = null;

    // Tab 2: Price History & Trend
    private final JComboBox<Product> historyProductCombo;
    private final JComboBox<String> historyMarketCombo;
    private final JButton loadHistoryButton;
    private final JLabel trendBadgeLabel;
    private final DefaultTableModel historyTableModel;
    private final JTable historyTable;
    private final PriceTrendChartPanel chartPanel;

    // Tab 3: Shopping List
    private final JComboBox<Product> basketProductCombo;
    private final JTextField basketQuantityField;
    private final JButton addToListButton;
    private final JButton removeFromListButton;
    private final JButton clearListButton;
    private final JButton calculateBestMarketButton;
    private final DefaultTableModel shoppingListModel;
    private final JTable shoppingListTable;
    private final JLabel bestMarketBannerLabel;
    private final DefaultTableModel marketTotalsModel;
    private final JTable marketTotalsTable;

    // Tab 4: Reports
    private final JTextField reportStartDateField;
    private final JTextField reportEndDateField;
    private final JButton generateReportButton;
    private final DefaultTableModel cheapestReportModel;
    private final DefaultTableModel expensiveReportModel;
    private final DefaultTableModel changesReportModel;

    private List<Market> cachedMarkets = List.of();
    private List<Product> cachedSearchProducts = List.of();

    public ShopperDashboardView(User currentUser) {
        setTitle("Smart Local Market Price Tracker — Shopper Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 730);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        refreshButton = UiTheme.createSecondaryButton("Refresh");
        logoutButton = UiTheme.createSecondaryButton("Logout");

        // Tab 1 components
        searchField = UiTheme.createTextField(16);
        categoryFilterCombo = new JComboBox<>();
        searchButton = UiTheme.createPrimaryButton("Search");
        resetSearchButton = UiTheme.createSecondaryButton("Reset");
        productsTableModel = createReadOnlyModel("ID", "Product", "Category", "Unit");
        productsTable = createStyledTable(productsTableModel);
        compareTitleLabel = new JLabel("Select a product on the left to compare prices across Kigali markets");
        compareTitleLabel.setFont(UiTheme.FONT_SUBTITLE);
        compareTitleLabel.setForeground(UiTheme.PRIMARY);
        cheapestBannerLabel = new JLabel(" ");
        cheapestBannerLabel.setFont(UiTheme.FONT_BODY_BOLD);
        cheapestBannerLabel.setForeground(UiTheme.SUCCESS);
        cheapestBannerLabel.setOpaque(true);
        cheapestBannerLabel.setBackground(UiTheme.SURFACE);
        cheapestBannerLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        compareTableModel = createReadOnlyModel("Market", "Location", "Latest Price (RWF)", "Date", "Status");
        compareTable = createStyledTable(compareTableModel);
        applyHighlightRenderer(compareTable, 4, "CHEAPEST");

        // Tab 2 components
        historyProductCombo = new JComboBox<>();
        historyMarketCombo = new JComboBox<>();
        loadHistoryButton = UiTheme.createPrimaryButton("View History");
        trendBadgeLabel = new JLabel("Trend: —");
        trendBadgeLabel.setFont(UiTheme.FONT_BODY_BOLD);
        trendBadgeLabel.setForeground(UiTheme.TEXT_PRIMARY);
        trendBadgeLabel.setOpaque(true);
        trendBadgeLabel.setBackground(new Color(226, 232, 240));
        trendBadgeLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        historyTableModel = createReadOnlyModel("Date", "Market", "Price (RWF)", "Unit");
        historyTable = createStyledTable(historyTableModel);
        chartPanel = new PriceTrendChartPanel();

        // Tab 3 components
        basketProductCombo = new JComboBox<>();
        basketQuantityField = UiTheme.createTextField(6);
        basketQuantityField.setText("1");
        addToListButton = UiTheme.createPrimaryButton("Add Item");
        removeFromListButton = UiTheme.createDangerButton("Remove Selected");
        clearListButton = UiTheme.createSecondaryButton("Clear List");
        calculateBestMarketButton = UiTheme.createPrimaryButton("Find Cheapest Market");
        shoppingListModel = createReadOnlyModel("Product", "Unit", "Quantity");
        shoppingListTable = createStyledTable(shoppingListModel);
        bestMarketBannerLabel = new JLabel("Add items and quantities, then click 'Find Cheapest Market'.");
        bestMarketBannerLabel.setFont(UiTheme.FONT_BODY_BOLD);
        bestMarketBannerLabel.setForeground(UiTheme.PRIMARY_DARK);
        bestMarketBannerLabel.setOpaque(true);
        bestMarketBannerLabel.setBackground(UiTheme.BACKGROUND);
        bestMarketBannerLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        marketTotalsModel = createReadOnlyModel("Market", "Location", "Items Priced", "Total Cost (RWF)", "Missing Items", "Status");
        marketTotalsTable = createStyledTable(marketTotalsModel);
        applyHighlightRenderer(marketTotalsTable, 5, "BEST MARKET");

        // Tab 4 components
        reportStartDateField = UiTheme.createTextField(10);
        reportStartDateField.setText(LocalDate.now().minusDays(30).toString());
        reportEndDateField = UiTheme.createTextField(10);
        reportEndDateField.setText(FormatUtil.today());
        generateReportButton = UiTheme.createPrimaryButton("Generate Report");
        cheapestReportModel = createReadOnlyModel("Product", "Unit", "Market", "Latest Price (RWF)", "Date");
        expensiveReportModel = createReadOnlyModel("Product", "Unit", "Market", "Latest Price (RWF)", "Date");
        changesReportModel = createReadOnlyModel("Product", "Market", "Start Price", "End Price", "Change (RWF)", "Change %");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(buildHeader(currentUser), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UiTheme.BACKGROUND);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));
        tabs.addTab("  Compare Prices  ", buildCompareTab());
        tabs.addTab("  Price History & Trends  ", buildHistoryTab());
        tabs.addTab("  Shopping List  ", buildShoppingListTab());
        tabs.addTab("  Reports  ", buildReportsTab());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildHeader(User currentUser) {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiTheme.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Smart Local Market Price Tracker — Shopper View");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Search products, compare Kigali market prices, track trends, and save on your shopping list");
        subtitle.setFont(UiTheme.FONT_SMALL);
        subtitle.setForeground(new Color(209, 250, 229));
        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JLabel userLabel = new JLabel("Welcome, " + currentUser.getUsername());
        userLabel.setFont(UiTheme.FONT_BODY_BOLD);
        userLabel.setForeground(Color.WHITE);
        actions.add(userLabel);
        actions.add(refreshButton);
        actions.add(logoutButton);

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);
        return topBar;
    }

    private JPanel buildCompareTab() {
        JPanel leftCard = new JPanel(new BorderLayout(0, 10));
        leftCard.setBackground(UiTheme.SURFACE);
        leftCard.setBorder(UiTheme.cardBorder());

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        searchPanel.add(UiTheme.createFieldLabel("Search Product"), gbc);
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        searchPanel.add(searchField, gbc);
        gbc.gridy = 2;
        searchPanel.add(UiTheme.createFieldLabel("Category"), gbc);
        gbc.gridy = 3;
        categoryFilterCombo.setPreferredSize(new Dimension(180, 32));
        searchPanel.add(categoryFilterCombo, gbc);

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchBtns.setOpaque(false);
        searchBtns.add(searchButton);
        searchBtns.add(resetSearchButton);
        gbc.gridy = 4;
        searchPanel.add(searchBtns, gbc);

        leftCard.add(searchPanel, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(productsTable), BorderLayout.CENTER);
        leftCard.setPreferredSize(new Dimension(370, 0));

        JPanel rightCard = new JPanel(new BorderLayout(0, 10));
        rightCard.setBackground(UiTheme.SURFACE);
        rightCard.setBorder(UiTheme.cardBorder());

        JPanel rightHeader = new JPanel(new BorderLayout(0, 6));
        rightHeader.setOpaque(false);
        rightHeader.add(compareTitleLabel, BorderLayout.NORTH);
        rightHeader.add(cheapestBannerLabel, BorderLayout.SOUTH);

        rightCard.add(rightHeader, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(compareTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        panel.add(leftCard, BorderLayout.WEST);
        panel.add(rightCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setBackground(UiTheme.SURFACE);
        controls.setBorder(UiTheme.cardBorder());
        controls.add(UiTheme.createFieldLabel("Product:"));
        historyProductCombo.setPreferredSize(new Dimension(200, 32));
        controls.add(historyProductCombo);
        controls.add(UiTheme.createFieldLabel("Market:"));
        historyMarketCombo.setPreferredSize(new Dimension(190, 32));
        controls.add(historyMarketCombo);
        controls.add(loadHistoryButton);
        controls.add(trendBadgeLabel);

        JPanel chartCard = new JPanel(new BorderLayout(0, 6));
        chartCard.setBackground(UiTheme.SURFACE);
        chartCard.setBorder(UiTheme.cardBorder());
        JLabel chartTitle = new JLabel("Price Movement Over Time (RWF)");
        chartTitle.setFont(UiTheme.FONT_SUBTITLE);
        chartTitle.setForeground(UiTheme.PRIMARY);
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        JPanel tableCard = new JPanel(new BorderLayout(0, 6));
        tableCard.setBackground(UiTheme.SURFACE);
        tableCard.setBorder(UiTheme.cardBorder());
        JLabel tableTitle = new JLabel("Recorded Price History");
        tableTitle.setFont(UiTheme.FONT_SUBTITLE);
        tableTitle.setForeground(UiTheme.TEXT_PRIMARY);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartCard, tableCard);
        split.setResizeWeight(0.5);
        split.setDividerSize(8);
        split.setBorder(null);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildShoppingListTab() {
        JPanel leftCard = new JPanel(new BorderLayout(0, 10));
        leftCard.setBackground(UiTheme.SURFACE);
        leftCard.setBorder(UiTheme.cardBorder());
        leftCard.setPreferredSize(new Dimension(410, 0));

        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel heading = new JLabel("Build Your Shopping List");
        heading.setFont(UiTheme.FONT_SUBTITLE);
        heading.setForeground(UiTheme.PRIMARY);
        addPanel.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.7;
        addPanel.add(UiTheme.createFieldLabel("Product"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.3;
        addPanel.add(UiTheme.createFieldLabel("Qty"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        basketProductCombo.setPreferredSize(new Dimension(210, 32));
        addPanel.add(basketProductCombo, gbc);
        gbc.gridx = 1;
        addPanel.add(basketQuantityField, gbc);

        JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        listButtons.setOpaque(false);
        listButtons.add(addToListButton);
        listButtons.add(removeFromListButton);
        listButtons.add(clearListButton);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        addPanel.add(listButtons, gbc);

        JPanel calcRow = new JPanel(new BorderLayout());
        calcRow.setOpaque(false);
        calcRow.add(calculateBestMarketButton, BorderLayout.CENTER);

        leftCard.add(addPanel, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(shoppingListTable), BorderLayout.CENTER);
        leftCard.add(calcRow, BorderLayout.SOUTH);

        JPanel rightCard = new JPanel(new BorderLayout(0, 10));
        rightCard.setBackground(UiTheme.SURFACE);
        rightCard.setBorder(UiTheme.cardBorder());

        JPanel rightHeader = new JPanel(new BorderLayout(0, 6));
        rightHeader.setOpaque(false);
        JLabel resultTitle = new JLabel("Total Cost Comparison by Market");
        resultTitle.setFont(UiTheme.FONT_SUBTITLE);
        resultTitle.setForeground(UiTheme.PRIMARY);
        rightHeader.add(resultTitle, BorderLayout.NORTH);
        rightHeader.add(bestMarketBannerLabel, BorderLayout.SOUTH);

        rightCard.add(rightHeader, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(marketTotalsTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        panel.add(leftCard, BorderLayout.WEST);
        panel.add(rightCard, BorderLayout.CENTER);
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

        JPanel topRow = new JPanel(new GridLayout(1, 2, 12, 0));
        topRow.setOpaque(false);
        topRow.add(wrapReportCard("Cheapest Latest Items", createStyledTable(cheapestReportModel)));
        topRow.add(wrapReportCard("Most Expensive Latest Items", createStyledTable(expensiveReportModel)));

        JPanel bottomRow = wrapReportCard("Biggest Price Changes in Selected Period", createStyledTable(changesReportModel));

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

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        return table;
    }

    private void applyHighlightRenderer(JTable table, int statusColumnIndex, String highlightText) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                Object statusObj = tbl.getValueAt(row, statusColumnIndex);
                boolean isHighlighted = statusObj != null && statusObj.toString().startsWith(highlightText);

                if (isSelected) {
                    c.setBackground(new Color(187, 247, 208));
                    c.setForeground(UiTheme.TEXT_PRIMARY);
                } else if (isHighlighted) {
                    c.setBackground(UiTheme.SUCCESS_BG);
                    c.setForeground(UiTheme.SUCCESS);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UiTheme.ROW_ALT);
                    c.setForeground(UiTheme.TEXT_PRIMARY);
                    c.setFont(UiTheme.FONT_BODY);
                }
                return c;
            }
        });
    }

    // ---- Listeners ----
    public void addRefreshListener(ActionListener l) { refreshButton.addActionListener(l); }
    public void addLogoutListener(ActionListener l) { logoutButton.addActionListener(l); }
    public void addSearchListener(ActionListener l) { searchButton.addActionListener(l); }
    public void addResetSearchListener(ActionListener l) { resetSearchButton.addActionListener(l); }
    public void addProductSelectionListener(Runnable onSelect) {
        productsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && productsTable.getSelectedRow() >= 0) {
                int modelRow = productsTable.convertRowIndexToModel(productsTable.getSelectedRow());
                selectedCompareProductId = Integer.parseInt(productsTableModel.getValueAt(modelRow, 0).toString());
                onSelect.run();
            }
        });
    }
    public void addLoadHistoryListener(ActionListener l) { loadHistoryButton.addActionListener(l); }
    public void addAddToListListener(ActionListener l) { addToListButton.addActionListener(l); }
    public void addRemoveFromListListener(ActionListener l) { removeFromListButton.addActionListener(l); }
    public void addClearListListener(ActionListener l) { clearListButton.addActionListener(l); }
    public void addCalculateBestMarketListener(ActionListener l) { calculateBestMarketButton.addActionListener(l); }
    public void addGenerateReportListener(ActionListener l) { generateReportButton.addActionListener(l); }

    // ---- Data setters ----
    public void setCategories(List<String> categories) {
        Object prev = categoryFilterCombo.getSelectedItem();
        categoryFilterCombo.removeAllItems();
        categoryFilterCombo.addItem("All");
        for (String cat : categories) {
            categoryFilterCombo.addItem(cat);
        }
        if (prev != null) {
            categoryFilterCombo.setSelectedItem(prev);
        }
    }

    public void setMarkets(List<Market> markets) {
        this.cachedMarkets = markets;
        Object prev = historyMarketCombo.getSelectedItem();
        historyMarketCombo.removeAllItems();
        historyMarketCombo.addItem("All Markets");
        for (Market m : markets) {
            historyMarketCombo.addItem(m.getName());
        }
        if (prev != null) {
            historyMarketCombo.setSelectedItem(prev);
        }
    }

    public void setAllProductsForDropdowns(List<Product> products) {
        historyProductCombo.removeAllItems();
        basketProductCombo.removeAllItems();
        for (Product p : products) {
            historyProductCombo.addItem(p);
            basketProductCombo.addItem(p);
        }
    }

    public void setSearchResults(List<Product> products) {
        this.cachedSearchProducts = products;
        productsTableModel.setRowCount(0);
        for (Product p : products) {
            productsTableModel.addRow(new Object[]{p.getProductId(), p.getName(), p.getCategory(), p.getUnit()});
        }
    }

    public void setPriceComparison(Product product, List<PriceRecord> latestPrices) {
        compareTableModel.setRowCount(0);
        if (product == null) {
            compareTitleLabel.setText("Select a product on the left to compare prices");
            cheapestBannerLabel.setText(" ");
            cheapestBannerLabel.setBackground(UiTheme.SURFACE);
            return;
        }

        compareTitleLabel.setText("Latest Prices for: " + product.getName() + " (" + product.getUnit() + ")");

        if (latestPrices.isEmpty()) {
            cheapestBannerLabel.setText("No prices have been recorded for this product yet.");
            cheapestBannerLabel.setForeground(UiTheme.WARNING);
            cheapestBannerLabel.setBackground(new Color(254, 243, 199));
            return;
        }

        double minPrice = latestPrices.get(0).getPrice();
        double maxPrice = latestPrices.get(latestPrices.size() - 1).getPrice();

        for (PriceRecord r : latestPrices) {
            boolean isCheapest = Math.abs(r.getPrice() - minPrice) < 0.009;
            String status = isCheapest ? "CHEAPEST" : "+" + FormatUtil.formatNumber(r.getPrice() - minPrice) + " RWF higher";
            compareTableModel.addRow(new Object[]{
                r.getMarketName(),
                r.getMarketLocation(),
                FormatUtil.formatRwf(r.getPrice()),
                r.getRecordedDate(),
                status
            });
        }

        PriceRecord best = latestPrices.get(0);
        double savings = maxPrice - minPrice;
        String savingsText = savings > 0.009 ? "  •  Save up to " + FormatUtil.formatRwf(savings) + " vs highest market!" : "";
        cheapestBannerLabel.setText("Cheapest Market: " + best.getMarketName() + " — " + FormatUtil.formatRwf(best.getPrice()) + savingsText);
        cheapestBannerLabel.setForeground(UiTheme.SUCCESS);
        cheapestBannerLabel.setBackground(UiTheme.SUCCESS_BG);
    }

    public void setPriceHistory(List<PriceRecord> history, String trendText) {
        historyTableModel.setRowCount(0);
        for (PriceRecord r : history) {
            historyTableModel.addRow(new Object[]{
                r.getRecordedDate(),
                r.getMarketName(),
                FormatUtil.formatRwf(r.getPrice()),
                r.getProductUnit()
            });
        }

        trendBadgeLabel.setText("Trend: " + trendText);
        if (trendText.startsWith("DOWN")) {
            trendBadgeLabel.setBackground(UiTheme.SUCCESS_BG);
            trendBadgeLabel.setForeground(UiTheme.SUCCESS);
        } else if (trendText.startsWith("UP")) {
            trendBadgeLabel.setBackground(UiTheme.DANGER_BG);
            trendBadgeLabel.setForeground(UiTheme.DANGER);
        } else {
            trendBadgeLabel.setBackground(new Color(226, 232, 240));
            trendBadgeLabel.setForeground(UiTheme.TEXT_PRIMARY);
        }

        chartPanel.setData(history);
    }

    public void setShoppingListItems(List<ShoppingItem> items) {
        shoppingListModel.setRowCount(0);
        for (ShoppingItem item : items) {
            shoppingListModel.addRow(new Object[]{
                item.getProduct().getName(),
                item.getProduct().getUnit(),
                FormatUtil.formatQuantity(item.getQuantity())
            });
        }
    }

    public void setShoppingListComparison(List<Object[]> rows, String bannerText, boolean hasWinner) {
        marketTotalsModel.setRowCount(0);
        for (Object[] row : rows) {
            marketTotalsModel.addRow(row);
        }
        bestMarketBannerLabel.setText(bannerText);
        if (hasWinner) {
            bestMarketBannerLabel.setBackground(UiTheme.SUCCESS_BG);
            bestMarketBannerLabel.setForeground(UiTheme.SUCCESS);
        } else {
            bestMarketBannerLabel.setBackground(new Color(254, 243, 199));
            bestMarketBannerLabel.setForeground(UiTheme.WARNING);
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

    // ---- Getters ----
    public String getSearchKeyword() { return searchField.getText(); }
    public String getSelectedCategory() {
        Object val = categoryFilterCombo.getSelectedItem();
        return val == null ? "All" : val.toString();
    }
    public Product getSelectedCompareProduct() {
        if (selectedCompareProductId == null) {
            return null;
        }
        for (Product p : cachedSearchProducts) {
            if (p.getProductId() == selectedCompareProductId) {
                return p;
            }
        }
        return null;
    }
    public void resetSearchInputs() {
        searchField.setText("");
        if (categoryFilterCombo.getItemCount() > 0) {
            categoryFilterCombo.setSelectedIndex(0);
        }
    }

    public Product getSelectedHistoryProduct() { return (Product) historyProductCombo.getSelectedItem(); }
    public Integer getSelectedHistoryMarketId() {
        Object val = historyMarketCombo.getSelectedItem();
        if (val == null || "All Markets".equals(val.toString())) {
            return null;
        }
        for (Market m : cachedMarkets) {
            if (m.getName().equalsIgnoreCase(val.toString())) {
                return m.getMarketId();
            }
        }
        return null;
    }

    public Product getSelectedBasketProduct() { return (Product) basketProductCombo.getSelectedItem(); }
    public String getBasketQuantityInput() { return basketQuantityField.getText(); }
    public void resetBasketQuantity() { basketQuantityField.setText("1"); }
    public int getSelectedShoppingListRow() {
        int viewRow = shoppingListTable.getSelectedRow();
        return viewRow < 0 ? -1 : shoppingListTable.convertRowIndexToModel(viewRow);
    }

    public String getReportStartDateInput() { return reportStartDateField.getText(); }
    public String getReportEndDateInput() { return reportEndDateField.getText(); }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Lightweight built-in Swing line chart so price trends display cleanly with no external chart JARs.
     */
    private static class PriceTrendChartPanel extends JPanel {
        private List<PriceRecord> data = List.of();

        PriceTrendChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(600, 220));
        }

        void setData(List<PriceRecord> records) {
            this.data = records == null ? List.of() : records;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padLeft = 72;
            int padRight = 28;
            int padTop = 24;
            int padBottom = 42;

            if (data.isEmpty()) {
                g2.setFont(UiTheme.FONT_BODY);
                g2.setColor(UiTheme.TEXT_SECONDARY);
                String msg = "Select a product and click 'View History' to plot its price trend.";
                int msgW = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, (width - msgW) / 2, height / 2);
                g2.dispose();
                return;
            }

            double min = Double.MAX_VALUE;
            double max = Double.MIN_VALUE;
            for (PriceRecord r : data) {
                min = Math.min(min, r.getPrice());
                max = Math.max(max, r.getPrice());
            }
            if (Math.abs(max - min) < 0.01) {
                min = Math.max(0, min - 100);
                max = max + 100;
            }

            int chartW = Math.max(10, width - padLeft - padRight);
            int chartH = Math.max(10, height - padTop - padBottom);

            // Grid lines & Y labels
            g2.setFont(UiTheme.FONT_SMALL);
            for (int i = 0; i <= 4; i++) {
                int y = padTop + (chartH * i) / 4;
                double val = max - ((max - min) * i) / 4.0;
                g2.setColor(new Color(226, 232, 240));
                g2.drawLine(padLeft, y, padLeft + chartW, y);
                g2.setColor(UiTheme.TEXT_SECONDARY);
                String label = FormatUtil.formatNumber(val);
                int lw = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, padLeft - lw - 8, y + 4);
            }

            // Axes
            g2.setColor(UiTheme.BORDER);
            g2.drawLine(padLeft, padTop, padLeft, padTop + chartH);
            g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

            int n = data.size();
            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = n == 1 ? padLeft + chartW / 2 : padLeft + (chartW * i) / (n - 1);
                double ratio = (data.get(i).getPrice() - min) / (max - min);
                ys[i] = padTop + chartH - (int) Math.round(ratio * chartH);
            }

            // Trend line
            g2.setColor(UiTheme.PRIMARY);
            g2.setStroke(new BasicStroke(2.5f));
            for (int i = 0; i < n - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            // Points & labels
            for (int i = 0; i < n; i++) {
                g2.setColor(UiTheme.PRIMARY);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
                g2.setColor(Color.WHITE);
                g2.fillOval(xs[i] - 2, ys[i] - 2, 4, 4);

                if (n <= 10 || i == 0 || i == n - 1 || i % Math.max(1, n / 6) == 0) {
                    g2.setColor(UiTheme.TEXT_SECONDARY);
                    String dateLbl = data.get(i).getRecordedDate();
                    int dw = g2.getFontMetrics().stringWidth(dateLbl);
                    g2.drawString(dateLbl, Math.max(padLeft - 10, Math.min(width - dw - 4, xs[i] - dw / 2)), padTop + chartH + 20);
                }
            }

            g2.dispose();
        }
    }
}