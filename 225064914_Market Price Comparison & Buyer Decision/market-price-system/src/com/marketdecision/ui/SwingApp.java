package com.marketdecision.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import com.marketdecision.model.Market;
import com.marketdecision.model.PriceEntry;
import com.marketdecision.model.Product;
import com.marketdecision.model.UnitType;
import com.marketdecision.repository.MySqlPriceRepository;
import com.marketdecision.service.BasketPlanner;
import com.marketdecision.service.CostCalculator;
import com.marketdecision.service.PriceValidator;
import com.marketdecision.service.UnitConverter;

public class SwingApp extends JFrame {
    private static final Color BG_APP = new Color(0xF4, 0xF6, 0xF9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SUBTLE = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    private static final Color ACCENT = new Color(0x0F, 0x76, 0x6E);
    private static final Color ACCENT_DARK = new Color(0x11, 0x5E, 0x59);
    private static final Color ROW_ALT = new Color(0xF8, 0xFA, 0xFC);

    private static final Color OK_BG = new Color(0xDC, 0xFC, 0xE7);
    private static final Color OK_FG = new Color(0x16, 0x65, 0x34);
    private static final Color WARN_BG = new Color(0xFE, 0xF3, 0xC7);
    private static final Color WARN_FG = new Color(0x92, 0x40, 0x0E);
    private static final Color BAD_BG = new Color(0xFE, 0xE2, 0xE2);
    private static final Color BAD_FG = new Color(0x99, 0x1B, 0x1B);

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MySqlPriceRepository repository = new MySqlPriceRepository();
    private final UnitConverter converter = new UnitConverter();
    private final CostCalculator calculator = new CostCalculator();
    private final PriceValidator validator = new PriceValidator(48L, new BigDecimal("0.40"));
    private final BasketPlanner planner = new BasketPlanner(converter, calculator);

    private final JLabel kpiEntriesValue = new JLabel("0");
    private final JLabel kpiAlertsValue = new JLabel("0");
    private final JLabel kpiBestSingleValue = new JLabel("—");
    private final JLabel kpiBestSingleSub = new JLabel("No complete market");
    private final JLabel kpiSplitValue = new JLabel("—");
    private final JLabel kpiSplitSub = new JLabel("Awaiting basket");

    private final DefaultTableModel pricesModel;
    private final TableRowSorter<DefaultTableModel> priceSorter;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> gradeFilterCombo =
            new JComboBox<>(new String[]{"All Grades", "Grade A", "Grade B", "Grade C"});

    private final JTextField basketQtyField = new JTextField("10", 6);
    private final JLabel winnerBannerLabel = new JLabel("Calculating recommendation...");
    private final DefaultTableModel plansModel;

    private final JComboBox<MarketItem> marketCombo = new JComboBox<>();
    private final JComboBox<ProductItem> productCombo = new JComboBox<>();
    private final JComboBox<UnitType> unitCombo = new JComboBox<>(UnitType.values());
    private final JTextField priceField = new JTextField(14);
    private final JLabel liveConversionLabel = new JLabel("Normalized: enter a price & unit");

    private List<PriceEntry> latestEntries = new ArrayList<>();

    public SwingApp() {
        super("Market Price Comparison & Buyer Decision System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);
        setLayout(new BorderLayout(0, 12));

        add(buildHeaderAndKpis(), BorderLayout.NORTH);

        String[] priceCols = {
                "ID", "Market", "Product", "Grade", "Recorded",
                "Raw Price", "Unit", "Price / kg", "Status", "Notes"
        };
        pricesModel = new DefaultTableModel(priceCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        priceSorter = new TableRowSorter<>(pricesModel);

        String[] planCols = {
                "Rank", "Strategy", "Markets", "Status",
                "Goods Cost", "Transport", "Total Cost"
        };
        plansModel = new DefaultTableModel(planCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBorder(new EmptyBorder(0, 16, 16, 16));
        tabs.addTab("  Market Prices  ", buildPricesTab());
        tabs.addTab("  Decision & Basket Planner  ", buildDecisionTab());
        tabs.addTab("  Add Price Entry  ", buildAddEntryTab());

        add(tabs, BorderLayout.CENTER);

        wireLiveConversionPreview();
        refreshData();
    }

    private JPanel buildHeaderAndKpis() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBackground(BG_APP);
        wrapper.setBorder(new EmptyBorder(16, 16, 0, 16));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel title = new JLabel("Market Price & Buyer Decision");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Unit-standardized comparisons, freshness flags, and true-cost routing");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);

        JButton refreshBtn = createPrimaryButton("Refresh Data");
        refreshBtn.addActionListener(e -> refreshData());

        titleRow.add(titles, BorderLayout.WEST);
        titleRow.add(refreshBtn, BorderLayout.EAST);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        kpis.add(createKpiCard("PRICE ENTRIES", kpiEntriesValue, "Loaded from MySQL"));
        kpis.add(createKpiCard("QUALITY ALERTS", kpiAlertsValue, "Stale or outlier entries"));
        kpis.add(createKpiCard("BEST SINGLE MARKET", kpiBestSingleValue, kpiBestSingleSub));
        kpis.add(createKpiCard("SPLIT BASKET", kpiSplitValue, kpiSplitSub));

        wrapper.add(titleRow, BorderLayout.NORTH);
        wrapper.add(kpis, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Object subtitleOrLabel) {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel sub = (subtitleOrLabel instanceof JLabel j)
                ? j
                : new JLabel(String.valueOf(subtitleOrLabel));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);

        card.add(lbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        return card;
    }

    private JPanel buildPricesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel filterCard = createCard();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));

        styleInput(searchField);
        DocumentListener filterListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyPriceFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyPriceFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyPriceFilters(); }
        };
        searchField.getDocument().addDocumentListener(filterListener);

        styleInput(gradeFilterCombo);
        gradeFilterCombo.addActionListener(e -> applyPriceFilters());

        JButton clearBtn = createSecondaryButton("Clear");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            gradeFilterCombo.setSelectedIndex(0);
        });

        filterCard.add(new JLabel("Filter:"));
        filterCard.add(searchField);
        filterCard.add(gradeFilterCombo);
        filterCard.add(clearBtn);

        JTable table = new JTable(pricesModel);
        table.setRowSorter(priceSorter);
        styleTable(table, 7, 8);

        JPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildDecisionTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_APP);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel topCard = createCard();
        topCard.setLayout(new BorderLayout(12, 8));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        styleInput(basketQtyField);
        JButton calcBtn = createPrimaryButton("Recalculate Plans");
        calcBtn.addActionListener(e -> recalculatePlans());

        controls.add(new JLabel("Basket quantity per product (kg):"));
        controls.add(basketQtyField);
        controls.add(calcBtn);

        winnerBannerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        winnerBannerLabel.setForeground(ACCENT_DARK);
        winnerBannerLabel.setBorder(new EmptyBorder(4, 10, 0, 0));

        topCard.add(controls, BorderLayout.NORTH);
        topCard.add(winnerBannerLabel, BorderLayout.SOUTH);

        JTable plansTable = new JTable(plansModel);
        styleTable(plansTable, 6, 3);

        JPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(plansTable), BorderLayout.CENTER);

        panel.add(topCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAddEntryTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_APP);
        outer.setBorder(new EmptyBorder(20, 0, 20, 0));

        JPanel card = createCard();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(540, 340));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        styleInput(marketCombo);
        styleInput(productCombo);
        styleInput(unitCombo);
        styleInput(priceField);

        liveConversionLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        liveConversionLabel.setForeground(TEXT_MUTED);

        JButton saveBtn = createPrimaryButton("Save Price Entry");
        saveBtn.addActionListener(e -> saveNewEntry());

        addFormRow(card, gbc, 0, "Market", marketCombo);
        addFormRow(card, gbc, 1, "Product", productCombo);
        addFormRow(card, gbc, 2, "Selling Unit", unitCombo);
        addFormRow(card, gbc, 3, "Price (for unit)", priceField);
        addFormRow(card, gbc, 4, "Preview", liveConversionLabel);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        card.add(saveBtn, gbc);

        outer.add(card);
        return outer;
    }

    private void addFormRow(JPanel card, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_PRIMARY);
        card.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        card.add(field, gbc);
    }

    private void wireLiveConversionPreview() {
        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePreview(); }
        };
        priceField.getDocument().addDocumentListener(listener);
        unitCombo.addActionListener(e -> updatePreview());
    }

    private void updatePreview() {
        UnitType unit = (UnitType) unitCombo.getSelectedItem();
        if (unit == null) return;
        try {
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                liveConversionLabel.setText("Enter a positive price");
                return;
            }
            if (!unit.isWeightConvertible() || unit.getDefaultKgFactor() == null) {
                liveConversionLabel.setText(unit.getLabel() + " requires a custom kg weight override");
                return;
            }
            BigDecimal perKg = price.divide(unit.getDefaultKgFactor(), 2, RoundingMode.HALF_UP);
            liveConversionLabel.setText("Normalized: " + perKg.toPlainString() + " / kg");
        } catch (NumberFormatException ignored) {
            liveConversionLabel.setText("Normalized: enter a valid price");
        }
    }

    private void applyPriceFilters() {
        List<RowFilter<DefaultTableModel, Object>> filters = new ArrayList<>();
        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query), 1, 2));
        }
        String grade = (String) gradeFilterCombo.getSelectedItem();
        if (grade != null && !"All Grades".equals(grade)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(grade) + "$", 3));
        }
        priceSorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void refreshData() {
        try {
            latestEntries = repository.findAllPriceEntries();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load from MySQL:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        pricesModel.setRowCount(0);
        LocalDateTime now = LocalDateTime.now();
        int alerts = 0;

        Map<Product, List<BigDecimal>> peersByProduct = latestEntries.stream()
                .filter(e -> e.getUnitType().isWeightConvertible())
                .collect(Collectors.groupingBy(
                        PriceEntry::getProduct,
                        Collectors.mapping(converter::toPricePerKg, Collectors.toList())
                ));

        Map<String, Market> markets = new LinkedHashMap<>();
        Map<String, Product> products = new LinkedHashMap<>();

        for (PriceEntry entry : latestEntries) {
            markets.putIfAbsent(entry.getMarket().getId(), entry.getMarket());
            products.putIfAbsent(entry.getProduct().getId(), entry.getProduct());

            String perKgText = "—";
            String statusText = "UNCONVERTED";
            String noteText = "Needs kg weight override";

            if (entry.getUnitType().isWeightConvertible()) {
                BigDecimal perKg = converter.toPricePerKg(entry);
                perKgText = perKg.toPlainString();
                List<BigDecimal> peers = peersByProduct.getOrDefault(entry.getProduct(), List.of());
                PriceValidator.ValidationReport report =
                        validator.validate(entry, peers, now, converter);
                statusText = report.isClean() ? "OK" : formatFlags(report);
                noteText = report.reason();
                if (!report.isClean()) alerts++;
            } else {
                alerts++;
            }

            pricesModel.addRow(new Object[]{
                    entry.getId(),
                    entry.getMarket().getName(),
                    entry.getProduct().getName(),
                    entry.getProduct().getGrade().getLabel(),
                    entry.getRecordedAt().format(TS_FMT),
                    entry.getPrice().toPlainString(),
                    entry.getUnitType().getLabel(),
                    perKgText,
                    statusText,
                    noteText
            });
        }

        kpiEntriesValue.setText(String.valueOf(latestEntries.size()));
        kpiAlertsValue.setText(String.valueOf(alerts));

        marketCombo.removeAllItems();
        for (Market m : markets.values()) marketCombo.addItem(new MarketItem(m));

        productCombo.removeAllItems();
        for (Product p : products.values()) productCombo.addItem(new ProductItem(p));

        recalculatePlans();
    }

    private String formatFlags(PriceValidator.ValidationReport report) {
        return report.flags().stream().map(Enum::name).collect(Collectors.joining(", "));
    }

    private void recalculatePlans() {
        plansModel.setRowCount(0);

        BigDecimal qtyKg;
        try {
            qtyKg = new BigDecimal(basketQtyField.getText().trim());
            if (qtyKg.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            winnerBannerLabel.setText("Enter a positive quantity in kg (e.g. 10 or 25).");
            return;
        }

        List<PriceEntry> convertible = latestEntries.stream()
                .filter(e -> e.getUnitType().isWeightConvertible())
                .toList();
        if (convertible.isEmpty()) {
            winnerBannerLabel.setText("No weight-convertible price entries available.");
            return;
        }

        Map<Product, BigDecimal> basket = new LinkedHashMap<>();
        for (PriceEntry entry : convertible) {
            basket.putIfAbsent(entry.getProduct(), qtyKg);
        }

        List<BasketPlanner.MarketPlan> singlePlans = planner.rankSingleMarketPlans(basket, convertible);
        BasketPlanner.MarketPlan splitPlan = planner.planSplitBasket(basket, convertible);

        int rank = 1;
        BasketPlanner.MarketPlan bestComplete = null;

        for (BasketPlanner.MarketPlan plan : singlePlans) {
            boolean complete = plan.missingProducts().isEmpty();
            if (complete && bestComplete == null) bestComplete = plan;

            String marketName = plan.marketsUsed().isEmpty() ? "None" : plan.marketsUsed().get(0).getName();
            String status = complete ? "COMPLETE" : "MISSING " + plan.missingProducts().size();

            plansModel.addRow(new Object[]{
                    "#" + rank++,
                    "Single Market",
                    marketName,
                    status,
                    plan.goodsCost().toPlainString(),
                    plan.transportCost().toPlainString(),
                    plan.totalCost().toPlainString()
            });
        }

        String splitMarkets = splitPlan.marketsUsed().stream()
                .map(Market::getName)
                .collect(Collectors.joining(" + "));
        String splitStatus = splitPlan.missingProducts().isEmpty()
                ? "COMPLETE"
                : "MISSING " + splitPlan.missingProducts().size();

        plansModel.addRow(new Object[]{
                "SPLIT",
                "Multi-Market",
                splitMarkets,
                splitStatus,
                splitPlan.goodsCost().toPlainString(),
                splitPlan.transportCost().toPlainString(),
                splitPlan.totalCost().toPlainString()
        });

        if (bestComplete != null) {
            String bestName = bestComplete.marketsUsed().get(0).getName();
            kpiBestSingleValue.setText(bestComplete.totalCost().toPlainString());
            kpiBestSingleSub.setText(bestName + " (complete)");

            BigDecimal diff = splitPlan.totalCost().subtract(bestComplete.totalCost());
            if (diff.compareTo(BigDecimal.ZERO) < 0) {
                winnerBannerLabel.setText("Recommended: Split Basket saves " + diff.abs() + " over best single market (" + bestName + ").");
            } else {
                winnerBannerLabel.setText("Recommended: " + bestName + " (Single Market) — saves " + diff + " vs. split basket.");
            }
        } else {
            kpiBestSingleValue.setText("—");
            kpiBestSingleSub.setText("No single market has all items");
            winnerBannerLabel.setText("No single market covers the full basket; review split-market plan.");
        }

        kpiSplitValue.setText(splitPlan.totalCost().toPlainString());
        kpiSplitSub.setText(splitPlan.marketsUsed().size() + " market(s) visited");
    }

    private void saveNewEntry() {
        MarketItem m = (MarketItem) marketCombo.getSelectedItem();
        ProductItem p = (ProductItem) productCombo.getSelectedItem();
        UnitType u = (UnitType) unitCombo.getSelectedItem();
        if (m == null || p == null || u == null) return;

        BigDecimal price;
        try {
            price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive price.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = "PE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PriceEntry entry = new PriceEntry(id, m.market(), p.product(), price, u, LocalDateTime.now());
        try {
            repository.insertPriceEntry(entry);
            priceField.setText("");
            refreshData();
            JOptionPane.showMessageDialog(this, "Saved entry " + id + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Insert failed:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));
        return card;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(new LineBorder(BORDER_SUBTLE), new EmptyBorder(7, 12, 7, 12)));
        return btn;
    }

    private void styleInput(JComponent c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.setPreferredSize(new Dimension(Math.max(c.getPreferredSize().width, 160), 34));
    }

    private void styleTable(JTable table, int moneyCol, int statusCol) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(ROW_ALT);
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                String text = value == null ? "" : value.toString();

                setHorizontalAlignment(col == moneyCol ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                if (isSelected) {
                    c.setBackground(new Color(0xCC, 0xFB, 0xF1));
                    c.setForeground(TEXT_PRIMARY);
                    return c;
                }

                if (col == statusCol) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if ("OK".equals(text) || "COMPLETE".equals(text)) {
                        c.setBackground(OK_BG);
                        c.setForeground(OK_FG);
                    } else if (text.contains("OUTLIER") || text.contains("MISSING")) {
                        c.setBackground(BAD_BG);
                        c.setForeground(BAD_FG);
                    } else {
                        c.setBackground(WARN_BG);
                        c.setForeground(WARN_FG);
                    }
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
    }

    private record MarketItem(Market market) {
        @Override public String toString() { return market.getName() + " (" + market.getLocation() + ")"; }
    }

    private record ProductItem(Product product) {
        @Override public String toString() { return product.getName() + " — " + product.getGrade().getLabel(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {}
            new SwingApp().setVisible(true);
        });
    }
}