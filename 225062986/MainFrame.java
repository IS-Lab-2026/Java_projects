
package com.profitline.view;

import com.profitline.dao.AnalyticsDAO;
import com.profitline.model.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.function.BiConsumer;

public class MainFrame extends JFrame {

    private static final Color NAVY = new Color(20, 35, 59);
    private static final Color BLUE = new Color(49, 105, 190);
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color TEXT = new Color(35, 48, 67);
    private static final Color MUTED = new Color(115, 128, 148);
    private static final Color BORDER = new Color(229, 233, 240);
    private static final Color GREEN = new Color(28, 145, 105);
    private static final Color RED = new Color(205, 75, 75);
    private static final Color PURPLE = new Color(130, 90, 190);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    private final JLabel pageTitle = new JLabel("Dashboard");
    private final JLabel pageSubtitle =
            new JLabel("Your business performance at a glance");

    private final JLabel userLabel = new JLabel("User");
    private final JLabel roleLabel = new JLabel("ROLE");

    private final JLabel revenueLabel = new JLabel("0.00 RWF");
    private final JLabel cogsLabel = new JLabel("0.00 RWF");
    private final JLabel expensesLabel = new JLabel("0.00 RWF");
    private final JLabel grossLabel = new JLabel("0.00 RWF");
    private final JLabel netLabel = new JLabel("0.00 RWF");
    private final JLabel stockLabel = new JLabel("0");
    private final JLabel totalProductsLabel = new JLabel("0");

    private final DefaultTableModel productModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Product", "SKU", "Cost Price",
                            "Selling Price", "Stock", "Reorder Level"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel transactionModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Type", "Product", "Quantity",
                            "Unit Price", "Amount", "Description", "Date"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel recentTransactionModel =
            new DefaultTableModel(
                    new String[]{"Type", "Product", "Amount", "Date"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel reportModel =
            new DefaultTableModel(
                    new String[]{
                            "Date", "Revenue", "Purchases",
                            "Expenses", "COGS", "Gross Profit", "Net Profit"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable productTable = new JTable(productModel);
    private final JTable transactionTable = new JTable(transactionModel);
    private final JTable recentTransactionTable =
            new JTable(recentTransactionModel);
    private final JTable reportTable = new JTable(reportModel);

    private final JButton addButton = new JButton("+ Add Product");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Archive");
    private final JButton refreshButton = new JButton("Refresh");

    private final JButton saleButton = new JButton("Record Sale");
    private final JButton purchaseButton = new JButton("Record Purchase");
    private final JButton expenseButton = new JButton("Record Expense");

    private final JButton generateReportButton =
            new JButton("Generate Report");

    private final JButton exportPdfButton =
            new JButton("Export PDF");

    private final JSpinner reportStartDate =
            new JSpinner(new SpinnerDateModel());

    private final JSpinner reportEndDate =
            new JSpinner(new SpinnerDateModel());

    private final JPanel chartContainer =
            new JPanel(new GridLayout(1, 2, 12, 12));

    private final JButton logoutButton = new JButton("Logout");

    private BiConsumer<LocalDate, LocalDate> reportAction =
            (start, end) -> {};

    private Runnable logoutAction = () -> {};

    private List<AnalyticsDAO.DailyReport> currentReports = List.of();

    public MainFrame() {

        setTitle("ProfitLine | Business Financial Management");
        setSize(1350, 850);
        setMinimumSize(new Dimension(1050, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        configureTables();
        configureButtons();
        configureDatePickers();
    }

    private void configureDatePickers() {

        reportStartDate.setEditor(
                new JSpinner.DateEditor(reportStartDate, "yyyy-MM-dd"));

        reportEndDate.setEditor(
                new JSpinner.DateEditor(reportEndDate, "yyyy-MM-dd"));

        reportStartDate.setValue(Date.from(
                LocalDate.now().withDayOfMonth(1)
                        .atStartOfDay(ZoneId.systemDefault()).toInstant()));

        reportEndDate.setValue(Date.from(
                LocalDate.now().atStartOfDay(
                        ZoneId.systemDefault()).toInstant()));
    }

    public void setCurrentUser(User user) {

        if (user == null) {
            userLabel.setText("Unknown User");
            roleLabel.setText("NO ROLE");
            return;
        }

        userLabel.setText(user.getFullName());
        roleLabel.setText(user.getRole().name());

        applyPermissions(user);
    }

    private void applyPermissions(User user) {

        boolean owner = user.isOwner();
        boolean manager = user.isManager();

        boolean canManageProducts = owner || manager;
        boolean canViewFinancials = owner || manager;

        addButton.setVisible(canManageProducts);
        editButton.setVisible(canManageProducts);
        deleteButton.setVisible(canManageProducts);

        purchaseButton.setVisible(canManageProducts);
        expenseButton.setVisible(canManageProducts);

        revenueLabel.setVisible(canViewFinancials);
        cogsLabel.setVisible(canViewFinancials);
        expensesLabel.setVisible(canViewFinancials);
        grossLabel.setVisible(canViewFinancials);
        netLabel.setVisible(canViewFinancials);

        reportTable.setVisible(canViewFinancials);
        chartContainer.setVisible(canViewFinancials);
        generateReportButton.setEnabled(canViewFinancials);
        exportPdfButton.setEnabled(canViewFinancials);
    }

    public void onLogout(Runnable action) {
        logoutAction = action;
        logoutButton.addActionListener(event -> logoutAction.run());
    }

    public void onGenerateReport(
            BiConsumer<LocalDate, LocalDate> action) {

        reportAction = action;

        generateReportButton.addActionListener(event -> {

            LocalDate start = getSelectedDate(reportStartDate);
            LocalDate end = getSelectedDate(reportEndDate);

            if (start.isAfter(end)) {
                showError("Start date cannot be after end date.");
                return;
            }

            generateReportButton.setEnabled(false);

            try {
                reportAction.accept(start, end);
            } catch (RuntimeException exception) {
                showError("Could not generate report: "
                        + exception.getMessage());
            } finally {
                generateReportButton.setEnabled(true);
            }
        });
    }

    private LocalDate getSelectedDate(JSpinner spinner) {

        Date date = (Date) spinner.getValue();

        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel brand = new JLabel("PROFITLINE");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));

        JLabel brandSubtitle = new JLabel("BUSINESS MANAGEMENT");
        brandSubtitle.setForeground(new Color(160, 177, 201));
        brandSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 9));

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(brandSubtitle);
        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuLabel = new JLabel("  MAIN MENU");
        menuLabel.setForeground(new Color(135, 153, 179));
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 10));

        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(navButton("▦    Dashboard", "dashboard"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("▤    Products", "products"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("⇄    Transactions", "transactions"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("＋    Record Transaction", "record"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("▥    Reports & Analytics", "reports"));

        sidebar.add(Box.createVerticalGlue());

        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        roleLabel.setForeground(new Color(160, 177, 201));
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));

        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        styleButton(logoutButton, RED);

        sidebar.add(userLabel);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(roleLabel);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(logoutButton);
        sidebar.add(Box.createVerticalStrut(15));

        JLabel footer = new JLabel("ProfitLine | Version 1.0");
        footer.setForeground(new Color(135, 153, 179));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 10));

        sidebar.add(footer);

        return sidebar;
    }

    private JButton navButton(String text, String page) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
        button.setPreferredSize(new Dimension(195, 47));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(new Color(220, 228, 240));
        button.setBackground(NAVY);
        button.setBorder(new EmptyBorder(0, 13, 0, 5));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(event -> navigate(page));

        return button;
    }

    private void navigate(String page) {

        cardLayout.show(contentCards, page);

        switch (page) {
            case "dashboard" ->
                    setPageHeading("Dashboard",
                            "Your business performance at a glance");
            case "products" ->
                    setPageHeading("Products",
                            "Manage your inventory and product information");
            case "transactions" ->
                    setPageHeading("Transactions",
                            "Review your business financial activities");
            case "record" ->
                    setPageHeading("Record Transaction",
                            "Record sales, purchases and expenses");
            case "reports" ->
                    setPageHeading("Reports & Analytics",
                            "Analyze your business performance over time");
        }
    }

    private void setPageHeading(String title, String subtitle) {
        pageTitle.setText(title);
        pageSubtitle.setText(subtitle);
    }

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(20, 30, 20, 30)));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 23));
        pageTitle.setForeground(TEXT);

        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pageSubtitle.setForeground(MUTED);

        heading.add(pageTitle);
        heading.add(Box.createVerticalStrut(5));
        heading.add(pageSubtitle);

        JLabel status = new JLabel(" ● SYSTEM ACTIVE ");
        status.setForeground(GREEN);
        status.setFont(new Font("SansSerif", Font.BOLD, 11));

        header.add(heading, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        contentCards.setBackground(BACKGROUND);

        contentCards.add(createDashboard(), "dashboard");
        contentCards.add(createProducts(), "products");
        contentCards.add(createTransactions(), "transactions");
        contentCards.add(createRecordPanel(), "record");
        contentCards.add(createReportsPanel(), "reports");

        main.add(header, BorderLayout.NORTH);
        main.add(contentCards, BorderLayout.CENTER);

        return main;
    }

    private JPanel createDashboard() {

        JPanel page = new JPanel(new BorderLayout(15, 20));

        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);

        JLabel sectionTitle = new JLabel("Financial Overview");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        sectionTitle.setForeground(TEXT);

        JLabel sectionDescription = new JLabel(
                "Monitor your revenue, costs and profitability.");

        sectionDescription.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sectionDescription.setForeground(MUTED);

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));

        labels.add(sectionTitle);
        labels.add(Box.createVerticalStrut(5));
        labels.add(sectionDescription);

        section.add(labels, BorderLayout.WEST);

        JPanel cards = new JPanel(new GridLayout(2, 4, 15, 15));
        cards.setOpaque(false);

        cards.add(createMetricCard(
                "TOTAL REVENUE", revenueLabel,
                "Income from sales", BLUE));

        cards.add(createMetricCard(
                "COST OF GOODS SOLD", cogsLabel,
                "Cost of sold inventory", PURPLE));

        cards.add(createMetricCard(
                "OPERATING EXPENSES", expensesLabel,
                "Business operating costs", RED));

        cards.add(createMetricCard(
                "GROSS PROFIT", grossLabel,
                "Revenue minus cost of goods sold", GREEN));

        cards.add(createMetricCard(
                "NET PROFIT", netLabel,
                "Profit after expenses", GREEN));

        cards.add(createMetricCard(
                "LOW STOCK PRODUCTS", stockLabel,
                "Products requiring attention",
                new Color(210, 145, 45)));

        cards.add(createMetricCard(
                "TOTAL PRODUCTS", totalProductsLabel,
                "Active products in inventory", BLUE));

        JPanel dashboardContent = new JPanel(new BorderLayout(15, 20));
        dashboardContent.setOpaque(false);

        JPanel recentPanel = new JPanel(new BorderLayout(0, 10));
        recentPanel.setOpaque(false);

        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        recentTitle.setForeground(TEXT);

        styleTable(recentTransactionTable);

        recentPanel.add(recentTitle, BorderLayout.NORTH);
        recentPanel.add(createTableCard(recentTransactionTable),
                BorderLayout.CENTER);

        dashboardContent.add(cards, BorderLayout.NORTH);
        dashboardContent.add(recentPanel, BorderLayout.CENTER);

        page.add(section, BorderLayout.NORTH);
        page.add(dashboardContent, BorderLayout.CENTER);

        return page;
    }

    private JPanel createMetricCard(
            String title,
            JLabel value,
            String description,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout(8, 12));

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(18, 17, 18, 17))));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(MUTED);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        value.setForeground(TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 23));

        JLabel desc = new JLabel(description);
        desc.setForeground(MUTED);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(desc, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createProducts() {

        JPanel page = new JPanel(new BorderLayout(12, 15));

        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel toolbar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        toolbar.setOpaque(false);

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(refreshButton);

        page.add(toolbar, BorderLayout.NORTH);
        page.add(createTableCard(productTable), BorderLayout.CENTER);

        return page;
    }

    private JPanel createTransactions() {

        JPanel page = new JPanel(new BorderLayout(12, 15));

        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(25, 28, 25, 28));

        JLabel title = new JLabel("Transaction History");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 17));

        page.add(title, BorderLayout.NORTH);
        page.add(createTableCard(transactionTable), BorderLayout.CENTER);

        return page;
    }

    private JPanel createReportsPanel() {

        JPanel page = new JPanel(new BorderLayout(15, 15));

        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Financial Performance Report");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT);

        JLabel description = new JLabel(
                "Analyze financial performance and export business reports.");

        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(description);

        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 8));

        filters.setBackground(Color.WHITE);
        filters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 10, 8, 10)));

        filters.add(new JLabel("Start Date:"));
        filters.add(reportStartDate);
        filters.add(new JLabel("End Date:"));
        filters.add(reportEndDate);

        styleButton(generateReportButton, BLUE);
        styleButton(exportPdfButton, GREEN);

        filters.add(generateReportButton);
        filters.add(exportPdfButton);

        exportPdfButton.addActionListener(
                event -> exportReportToPdf());

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        top.add(heading, BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);

        reportTable.setAutoCreateRowSorter(true);

        JPanel reportCard = createTableCard(reportTable);

        chartContainer.setBackground(BACKGROUND);
        chartContainer.setBorder(null);

        JLabel chartPlaceholder = new JLabel(
                "Generate a report to view financial performance charts.",
                SwingConstants.CENTER);

        chartPlaceholder.setForeground(MUTED);

        JPanel placeholderPanel = new JPanel(new BorderLayout());
        placeholderPanel.setBackground(Color.WHITE);
        placeholderPanel.setBorder(BorderFactory.createLineBorder(BORDER));
        placeholderPanel.add(chartPlaceholder, BorderLayout.CENTER);

        chartContainer.add(placeholderPanel);

        JPanel analyticsContent = new JPanel(new BorderLayout(12, 12));
        analyticsContent.setBackground(BACKGROUND);
        analyticsContent.add(chartContainer, BorderLayout.CENTER);
        analyticsContent.add(reportCard, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(analyticsContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setBackground(BACKGROUND);

        page.add(top, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);

        return page;
    }

    private void updateChart(List<AnalyticsDAO.DailyReport> reports) {

        chartContainer.removeAll();

        if (reports == null || reports.isEmpty()) {

            JLabel placeholder = new JLabel(
                    "No financial data available for the selected period.",
                    SwingConstants.CENTER);

            placeholder.setForeground(MUTED);
            chartContainer.add(createChartCard(placeholder));

            chartContainer.revalidate();
            chartContainer.repaint();
            return;
        }

        DefaultCategoryDataset revenueDataset =
                new DefaultCategoryDataset();

        DefaultCategoryDataset profitDataset =
                new DefaultCategoryDataset();

        for (AnalyticsDAO.DailyReport report : reports) {

            String date = report.date().toString();

            revenueDataset.addValue(
                    report.revenue(), "Revenue", date);

            revenueDataset.addValue(
                    report.expenses(), "Operating Expenses", date);

            profitDataset.addValue(
                    report.grossProfit(), "Gross Profit", date);

            profitDataset.addValue(
                    report.netProfit(), "Net Profit", date);
        }

        JFreeChart revenueChart = ChartFactory.createLineChart(
                "Revenue vs. Operating Expenses",
                "Date",
                "Amount (RWF)",
                revenueDataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false);

        JFreeChart profitChart = ChartFactory.createLineChart(
                "Profitability Analysis",
                "Date",
                "Amount (RWF)",
                profitDataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false);

        styleChart(revenueChart);
        styleChart(profitChart);

        ChartPanel revenuePanel = new ChartPanel(revenueChart);
        ChartPanel profitPanel = new ChartPanel(profitChart);

        revenuePanel.setMouseWheelEnabled(true);
        profitPanel.setMouseWheelEnabled(true);

        chartContainer.setLayout(new GridLayout(1, 2, 12, 12));

        chartContainer.add(createChartCard(revenuePanel));
        chartContainer.add(createChartCard(profitPanel));

        chartContainer.revalidate();
        chartContainer.repaint();
    }

    private void styleChart(JFreeChart chart) {

        chart.setBackgroundPaint(Color.WHITE);

        if (chart.getTitle() != null) {
            chart.getTitle().setPaint(TEXT);
            chart.getTitle().setFont(
                    new Font("SansSerif", Font.BOLD, 14));
        }

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(BORDER);
        plot.setRangeGridlinePaint(BORDER);
        plot.setOutlineVisible(false);

        if (plot.getRangeAxis() instanceof NumberAxis axis) {
            axis.setNumberFormatOverride(
                    java.text.NumberFormat.getNumberInstance());
        }

        if (chart.getLegend() != null) {
            chart.getLegend().setItemFont(
                    new Font("SansSerif", Font.PLAIN, 10));
        }
    }

    private JPanel createChartCard(Component component) {

        JPanel card = new JPanel(new BorderLayout());

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 8, 8, 8)));

        component.setPreferredSize(new Dimension(480, 300));

        card.add(component, BorderLayout.CENTER);

        return card;
    }

    private void exportReportToPdf() {

        if (currentReports == null || currentReports.isEmpty()) {
            showError("Generate a report with data before exporting.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save ProfitLine Financial Report");
        chooser.setSelectedFile(
                new File("ProfitLine_Financial_Report.pdf"));

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        if (file.exists()) {

            int overwrite = JOptionPane.showConfirmDialog(
                    this,
                    "This file already exists. Replace it?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION);

            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Document document = new Document(
                com.lowagie.text.PageSize.A4.rotate());

        try (FileOutputStream output = new FileOutputStream(file)) {

            PdfWriter.getInstance(document, output);

            document.open();

            Paragraph heading = new Paragraph(
                    "PROFITLINE - FINANCIAL PERFORMANCE REPORT");

            heading.setAlignment(Element.ALIGN_CENTER);
            heading.setSpacingAfter(12);
            document.add(heading);

            Paragraph period = new Paragraph(
                    "Reporting period: "
                            + getSelectedDate(reportStartDate)
                            + " to "
                            + getSelectedDate(reportEndDate));

            period.setSpacingAfter(15);
            document.add(period);

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);

            table.setWidths(new float[]{
                    1.1f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f
            });

            String[] headers = {
                    "Date", "Revenue", "Purchases",
                    "Expenses", "COGS", "Gross Profit", "Net Profit"
            };

            for (String header : headers) {
                table.addCell(new Phrase(header));
            }

            BigDecimal totalRevenue = BigDecimal.ZERO;
            BigDecimal totalPurchases = BigDecimal.ZERO;
            BigDecimal totalExpenses = BigDecimal.ZERO;
            BigDecimal totalCogs = BigDecimal.ZERO;
            BigDecimal totalGrossProfit = BigDecimal.ZERO;
            BigDecimal totalNetProfit = BigDecimal.ZERO;

            for (AnalyticsDAO.DailyReport report : currentReports) {

                table.addCell(report.date().toString());
                table.addCell(money(report.revenue()));
                table.addCell(money(report.purchases()));
                table.addCell(money(report.expenses()));
                table.addCell(money(report.cogs()));
                table.addCell(money(report.grossProfit()));
                table.addCell(money(report.netProfit()));

                totalRevenue = totalRevenue.add(report.revenue());
                totalPurchases = totalPurchases.add(report.purchases());
                totalExpenses = totalExpenses.add(report.expenses());
                totalCogs = totalCogs.add(report.cogs());
                totalGrossProfit = totalGrossProfit.add(report.grossProfit());
                totalNetProfit = totalNetProfit.add(report.netProfit());
            }

            table.addCell(new Phrase("TOTAL"));
            table.addCell(money(totalRevenue));
            table.addCell(money(totalPurchases));
            table.addCell(money(totalExpenses));
            table.addCell(money(totalCogs));
            table.addCell(money(totalGrossProfit));
            table.addCell(money(totalNetProfit));

            document.add(table);

            Paragraph footer = new Paragraph(
                    "\nGenerated by ProfitLine Business Management System.");

            footer.setSpacingBefore(15);
            document.add(footer);

            document.close();

            showMessage("PDF report exported successfully:\n"
                    + file.getAbsolutePath());

        } catch (Exception exception) {

            if (document.isOpen()) {
                document.close();
            }

            showError("Could not export PDF: "
                    + exception.getMessage());
        }
    }

    private JPanel createRecordPanel() {

        JPanel page = new JPanel(new BorderLayout(15, 20));

        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("Choose Transaction Type");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Select the type of financial activity you want to record.");

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        JPanel actions = new JPanel(new GridLayout(1, 3, 18, 18));
        actions.setOpaque(false);

        actions.add(createActionCard(
                "SALE",
                "Record products sold to customers.",
                saleButton, BLUE));

        actions.add(createActionCard(
                "PURCHASE",
                "Record inventory purchased from suppliers.",
                purchaseButton, GREEN));

        actions.add(createActionCard(
                "EXPENSE",
                "Record operating and business expenses.",
                expenseButton, RED));

        page.add(heading, BorderLayout.NORTH);
        page.add(actions, BorderLayout.CENTER);

        return page;
    }

    private JPanel createActionCard(
            String title,
            String description,
            JButton button,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout(10, 20));

        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(25, 18, 25, 18)));

        JLabel name = new JLabel(title);
        name.setForeground(accent);
        name.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel desc = new JLabel(
                "<html><div style='width:180px'>"
                        + description + "</div></html>");

        desc.setForeground(MUTED);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));

        styleButton(button, accent);

        card.add(name, BorderLayout.NORTH);
        card.add(desc, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createTableCard(JTable table) {

        JPanel card = new JPanel(new BorderLayout());

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(BORDER));

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private void configureTables() {

        styleTable(productTable);
        styleTable(transactionTable);
        styleTable(recentTransactionTable);
        styleTable(reportTable);

        productTable.setAutoCreateRowSorter(true);
        transactionTable.setAutoCreateRowSorter(true);
        recentTransactionTable.setAutoCreateRowSorter(true);
        reportTable.setAutoCreateRowSorter(true);
    }

    private void styleTable(JTable table) {

        table.setRowHeight(38);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setGridColor(BORDER);

        table.setSelectionBackground(new Color(225, 237, 253));
        table.setSelectionForeground(TEXT);

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();

        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBackground(new Color(242, 245, 250));
        header.setForeground(TEXT);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);
    }

    private void configureButtons() {

        styleButton(addButton, BLUE);
        styleButton(editButton, new Color(85, 100, 125));
        styleButton(deleteButton, RED);
        styleButton(refreshButton, new Color(85, 100, 125));

        styleButton(saleButton, BLUE);
        styleButton(purchaseButton, GREEN);
        styleButton(expenseButton, RED);
    }

    private void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));

        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 17, 11, 17));

        button.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));
    }

    public void updateDashboard(FinancialSummary summary) {

        if (summary == null) {
            return;
        }

        revenueLabel.setText(money(summary.getRevenue()));
        cogsLabel.setText(money(summary.getCostOfGoodsSold()));
        expensesLabel.setText(money(summary.getExpenses()));

        grossLabel.setText(money(summary.getGrossProfit()));
        netLabel.setText(money(summary.getNetProfit()));

        stockLabel.setText(
                String.valueOf(summary.getLowStockCount()));

        netLabel.setForeground(
                summary.getNetProfit().signum() < 0 ? RED : GREEN);

        grossLabel.setForeground(
                summary.getGrossProfit().signum() < 0 ? RED : GREEN);
    }

    public void updateReports(List<AnalyticsDAO.DailyReport> reports) {

        reportModel.setRowCount(0);

        currentReports = reports == null
                ? List.of()
                : List.copyOf(reports);

        if (reports == null) {
            updateChart(List.of());
            return;
        }

        for (AnalyticsDAO.DailyReport report : reports) {

            reportModel.addRow(new Object[]{
                    report.date(),
                    money(report.revenue()),
                    money(report.purchases()),
                    money(report.expenses()),
                    money(report.cogs()),
                    money(report.grossProfit()),
                    money(report.netProfit())
            });
        }

        updateChart(reports);

        if (reports.isEmpty()) {
            showMessage("No transactions were found for this date range.");
        }
    }

    public void updateProducts(List<Product> products) {

        productModel.setRowCount(0);

        totalProductsLabel.setText(
                String.valueOf(products == null ? 0 : products.size()));

        if (products == null) {
            return;
        }

        for (Product p : products) {

            productModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getSku(),
                    p.getCostPrice(),
                    p.getSellingPrice(),
                    p.getQuantity(),
                    p.getReorderLevel()
            });
        }
    }

    public void updateTransactions(
            List<BusinessTransaction> transactions) {

        transactionModel.setRowCount(0);
        recentTransactionModel.setRowCount(0);

        if (transactions == null) {
            return;
        }

        for (BusinessTransaction t : transactions) {

            transactionModel.addRow(new Object[]{
                    t.getId(),
                    t.getType(),
                    t.getProductName(),
                    t.getQuantity(),
                    t.getUnitPrice(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getDate()
            });
        }

        for (int i = 0; i < Math.min(5, transactions.size()); i++) {

            BusinessTransaction t = transactions.get(i);

            recentTransactionModel.addRow(new Object[]{
                    t.getType(),
                    t.getProductName(),
                    money(t.getAmount()),
                    t.getDate()
            });
        }
    }

    public int getSelectedProductId() {

        int row = productTable.getSelectedRow();

        if (row == -1) {
            return -1;
        }

        row = productTable.convertRowIndexToModel(row);

        return (int) productModel.getValueAt(row, 0);
    }

    public Product getSelectedProduct() {

        int row = productTable.getSelectedRow();

        if (row == -1) {
            return null;
        }

        row = productTable.convertRowIndexToModel(row);

        return new Product(
                (int) productModel.getValueAt(row, 0),
                productModel.getValueAt(row, 1).toString(),
                productModel.getValueAt(row, 2).toString(),
                new BigDecimal(productModel.getValueAt(row, 3).toString()),
                new BigDecimal(productModel.getValueAt(row, 4).toString()),
                (int) productModel.getValueAt(row, 5),
                (int) productModel.getValueAt(row, 6)
        );
    }

    public void onAdd(Runnable action) {
        addButton.addActionListener(event -> action.run());
    }

    public void onEdit(Runnable action) {
        editButton.addActionListener(event -> action.run());
    }

    public void onDelete(Runnable action) {
        deleteButton.addActionListener(event -> action.run());
    }

    public void onRefresh(Runnable action) {
        refreshButton.addActionListener(event -> action.run());
    }

    public void onSale(Runnable action) {
        saleButton.addActionListener(event -> action.run());
    }

    public void onPurchase(Runnable action) {
        purchaseButton.addActionListener(event -> action.run());
    }

    public void onExpense(Runnable action) {
        expenseButton.addActionListener(event -> action.run());
    }

    public void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "ProfitLine",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "ProfitLine Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public int askInt(String label, int defaultValue) {

        String value = JOptionPane.showInputDialog(
                this, label, defaultValue);

        if (value == null) {
            return -1;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            showError("Please enter a valid whole number.");
            return -1;
        }
    }

    public String askText(String label) {
        return JOptionPane.showInputDialog(this, label);
    }

    public BigDecimal askMoney(String label) {

        String value = JOptionPane.showInputDialog(this, label);

        if (value == null) {
            return null;
        }

        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            showError("Please enter a valid monetary amount.");
            return null;
        }
    }

    public int askProductId(List<Product> products) {

        if (products == null || products.isEmpty()) {
            showMessage("Please add a product first.");
            return -1;
        }

        Product selected = (Product) JOptionPane.showInputDialog(
                this,
                "Select a product:",
                "Choose Product",
                JOptionPane.QUESTION_MESSAGE,
                null,
                products.toArray(),
                products.get(0));

        return selected == null ? -1 : selected.getId();
    }

    private String money(BigDecimal value) {

        if (value == null) {
            value = BigDecimal.ZERO;
        }

        return String.format("%,.2f RWF", value);
    }

    public void showTab(int index) {

        switch (index) {
            case 0 -> navigate("dashboard");
            case 1 -> navigate("products");
            case 2 -> navigate("transactions");
            case 3 -> navigate("record");
            case 4 -> navigate("reports");
            default -> navigate("dashboard");
        }
    }
}
