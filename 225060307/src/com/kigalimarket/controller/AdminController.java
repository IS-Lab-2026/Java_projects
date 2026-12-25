package com.kigalimarket.controller;

import com.kigalimarket.dao.MarketDAO;
import com.kigalimarket.dao.PriceRecordDAO;
import com.kigalimarket.dao.PriceRecordDAO.PriceChangeRow;
import com.kigalimarket.dao.ProductDAO;
import com.kigalimarket.model.Market;
import com.kigalimarket.model.PriceRecord;
import com.kigalimarket.model.Product;
import com.kigalimarket.util.FormatUtil;
import com.kigalimarket.view.AdminDashboardView;
import java.sql.SQLException;
import java.util.List;

public class AdminController {

    private final AdminDashboardView view;
    private final MarketDAO marketDAO;
    private final ProductDAO productDAO;
    private final PriceRecordDAO priceRecordDAO;
    private final Runnable onLogout;

    public AdminController(AdminDashboardView view,
                           MarketDAO marketDAO,
                           ProductDAO productDAO,
                           PriceRecordDAO priceRecordDAO,
                           Runnable onLogout) {
        this.view = view;
        this.marketDAO = marketDAO;
        this.productDAO = productDAO;
        this.priceRecordDAO = priceRecordDAO;
        this.onLogout = onLogout;

        bindEvents();
        refreshAllData();
    }

    private void bindEvents() {
        view.addLogoutListener(e -> {
            view.dispose();
            onLogout.run();
        });
        view.addRefreshAllListener(e -> refreshAllData());

        view.addAddMarketListener(e -> handleAddMarket());
        view.addUpdateMarketListener(e -> handleUpdateMarket());
        view.addDeleteMarketListener(e -> handleDeleteMarket());
        view.addClearMarketListener(e -> view.clearMarketForm());

        view.addAddProductListener(e -> handleAddProduct());
        view.addUpdateProductListener(e -> handleUpdateProduct());
        view.addDeleteProductListener(e -> handleDeleteProduct());
        view.addClearProductListener(e -> view.clearProductForm());

        view.addAddPriceListener(e -> handleAddPrice());
        view.addUpdatePriceListener(e -> handleUpdatePrice());
        view.addDeletePriceListener(e -> handleDeletePrice());
        view.addClearPriceListener(e -> view.clearPriceForm());
        view.addApplyPriceFilterListener(e -> handleFilterPrices());
        view.addResetPriceFilterListener(e -> {
            view.clearPriceFilters();
            refreshPricesOnly();
        });

        view.addGenerateReportListener(e -> refreshReports());
    }

    private void refreshAllData() {
        try {
            List<Market> markets = marketDAO.getAllMarkets();
            List<Product> products = productDAO.getAllProducts();
            List<PriceRecord> records = priceRecordDAO.getAllPriceRecords();

            view.setMarkets(markets);
            view.setProducts(products);
            view.setPriceRecords(records);
            view.updateStats(markets.size(), products.size(), records.size());
            refreshReports();
        } catch (SQLException ex) {
            view.showError("Failed to load data: " + ex.getMessage());
        }
    }

    private void refreshPricesOnly() {
        try {
            List<PriceRecord> records = priceRecordDAO.getAllPriceRecords();
            view.setPriceRecords(records);
            int marketCount = marketDAO.getAllMarkets().size();
            int productCount = productDAO.getAllProducts().size();
            view.updateStats(marketCount, productCount, records.size());
        } catch (SQLException ex) {
            view.showError("Failed to refresh prices: " + ex.getMessage());
        }
    }

    private void refreshReports() {
        String startDate = view.getReportStartDateInput().trim();
        String endDate = view.getReportEndDateInput().trim();

        if (!FormatUtil.isValidDate(startDate) || !FormatUtil.isValidDate(endDate)) {
            view.showError("Report dates must use YYYY-MM-DD format (e.g., 2026-12-01).");
            return;
        }
        if (startDate.compareTo(endDate) > 0) {
            view.showError("Report 'From' date cannot be after 'To' date.");
            return;
        }

        try {
            List<PriceRecord> cheapest = priceRecordDAO.getLatestPricesRanked(true, 15);
            List<PriceRecord> expensive = priceRecordDAO.getLatestPricesRanked(false, 15);
            List<PriceChangeRow> changes = priceRecordDAO.getBiggestPriceChanges(startDate, endDate);
            view.setReportData(cheapest, expensive, changes);
        } catch (SQLException ex) {
            view.showError("Failed to generate report: " + ex.getMessage());
        }
    }

    private void handleAddMarket() {
        String name = view.getMarketNameInput().trim();
        String location = view.getMarketLocationInput().trim();

        if (name.isEmpty() || location.isEmpty()) {
            view.showError("Please enter both Market Name and Location.");
            return;
        }

        try {
            if (marketDAO.marketNameExists(name, -1)) {
                view.showError("A market named \"" + name + "\" already exists.");
                return;
            }
            if (marketDAO.addMarket(new Market(name, location))) {
                view.clearMarketForm();
                refreshAllData();
                view.showInfo("Market \"" + name + "\" added successfully.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to add market: " + ex.getMessage());
        }
    }

    private void handleUpdateMarket() {
        Integer marketId = view.getSelectedMarketId();
        if (marketId == null) {
            view.showError("Select a market from the table first to update.");
            return;
        }

        String name = view.getMarketNameInput().trim();
        String location = view.getMarketLocationInput().trim();
        if (name.isEmpty() || location.isEmpty()) {
            view.showError("Market Name and Location cannot be empty.");
            return;
        }

        try {
            if (marketDAO.marketNameExists(name, marketId)) {
                view.showError("Another market already uses the name \"" + name + "\".");
                return;
            }
            if (marketDAO.updateMarket(new Market(marketId, name, location))) {
                view.clearMarketForm();
                refreshAllData();
                view.showInfo("Market updated successfully.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to update market: " + ex.getMessage());
        }
    }

    private void handleDeleteMarket() {
        Integer marketId = view.getSelectedMarketId();
        if (marketId == null) {
            view.showError("Select a market from the table first to delete.");
            return;
        }
        String name = view.getMarketNameInput().trim();
        if (!view.confirmDelete("market \"" + name + "\" and its price records")) {
            return;
        }

        try {
            if (marketDAO.deleteMarket(marketId)) {
                view.clearMarketForm();
                refreshAllData();
                view.showInfo("Market deleted.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to delete market: " + ex.getMessage());
        }
    }

    private void handleAddProduct() {
        String name = view.getProductNameInput().trim();
        String category = view.getProductCategoryInput().trim();
        String unit = view.getProductUnitInput().trim();

        if (name.isEmpty() || category.isEmpty() || unit.isEmpty()) {
            view.showError("Please enter Product Name, Category, and Unit.");
            return;
        }

        try {
            if (productDAO.addProduct(new Product(name, category, unit))) {
                view.clearProductForm();
                refreshAllData();
                view.showInfo("Product \"" + name + "\" added successfully.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to add product: " + ex.getMessage());
        }
    }

    private void handleUpdateProduct() {
        Integer productId = view.getSelectedProductId();
        if (productId == null) {
            view.showError("Select a product from the table first to update.");
            return;
        }

        String name = view.getProductNameInput().trim();
        String category = view.getProductCategoryInput().trim();
        String unit = view.getProductUnitInput().trim();
        if (name.isEmpty() || category.isEmpty() || unit.isEmpty()) {
            view.showError("Product Name, Category, and Unit cannot be empty.");
            return;
        }

        try {
            if (productDAO.updateProduct(new Product(productId, name, category, unit))) {
                view.clearProductForm();
                refreshAllData();
                view.showInfo("Product updated successfully.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to update product: " + ex.getMessage());
        }
    }

    private void handleDeleteProduct() {
        Integer productId = view.getSelectedProductId();
        if (productId == null) {
            view.showError("Select a product from the table first to delete.");
            return;
        }
        String name = view.getProductNameInput().trim();
        if (!view.confirmDelete("product \"" + name + "\" and its price records")) {
            return;
        }

        try {
            if (productDAO.deleteProduct(productId)) {
                view.clearProductForm();
                refreshAllData();
                view.showInfo("Product deleted.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to delete product: " + ex.getMessage());
        }
    }

    private void handleAddPrice() {
        if (!view.hasMarketsAndProducts()) {
            view.showError("Please add at least one Market and one Product first.");
            return;
        }

        Market market = view.getSelectedPriceMarket();
        Product product = view.getSelectedPriceProduct();
        Double price = FormatUtil.parsePositiveDouble(view.getPriceAmountInput());
        String date = view.getPriceDateInput().trim();

        if (market == null || product == null) {
            view.showError("Please select both a Market and a Product.");
            return;
        }
        if (price == null) {
            view.showError("Please enter a valid positive price in RWF.");
            return;
        }
        if (!FormatUtil.isValidDate(date)) {
            view.showError("Date must use YYYY-MM-DD format (e.g., " + FormatUtil.today() + ").");
            return;
        }

        try {
            PriceRecord record = new PriceRecord(product.getProductId(), market.getMarketId(), price, date);
            if (priceRecordDAO.addPriceRecord(record)) {
                view.clearPriceForm();
                refreshPricesOnly();
                refreshReports();
                view.showInfo("Price saved: " + product.getName() + " at " + market.getName() + " — " + FormatUtil.formatRwf(price));
            }
        } catch (SQLException ex) {
            view.showError("Failed to save price: " + ex.getMessage());
        }
    }

    private void handleUpdatePrice() {
        Integer recordId = view.getSelectedRecordId();
        if (recordId == null) {
            view.showError("Select a price record from the table first to update.");
            return;
        }

        Market market = view.getSelectedPriceMarket();
        Product product = view.getSelectedPriceProduct();
        Double price = FormatUtil.parsePositiveDouble(view.getPriceAmountInput());
        String date = view.getPriceDateInput().trim();

        if (market == null || product == null) {
            view.showError("Please select both a Market and a Product.");
            return;
        }
        if (price == null) {
            view.showError("Please enter a valid positive price in RWF.");
            return;
        }
        if (!FormatUtil.isValidDate(date)) {
            view.showError("Date must use YYYY-MM-DD format (e.g., " + FormatUtil.today() + ").");
            return;
        }

        try {
            PriceRecord updated = new PriceRecord(recordId, product.getProductId(), market.getMarketId(), price, date);
            if (priceRecordDAO.updatePriceRecord(updated)) {
                view.clearPriceForm();
                refreshPricesOnly();
                refreshReports();
                view.showInfo("Price record updated successfully.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to update price: " + ex.getMessage());
        }
    }

    private void handleDeletePrice() {
        Integer recordId = view.getSelectedRecordId();
        if (recordId == null) {
            view.showError("Select a price record from the table first to delete.");
            return;
        }
        if (!view.confirmDelete("this price record")) {
            return;
        }

        try {
            if (priceRecordDAO.deletePriceRecord(recordId)) {
                view.clearPriceForm();
                refreshPricesOnly();
                refreshReports();
                view.showInfo("Price record deleted.");
            }
        } catch (SQLException ex) {
            view.showError("Failed to delete price record: " + ex.getMessage());
        }
    }

    private void handleFilterPrices() {
        Integer marketId = view.getFilterMarketId();
        String dateFilter = view.getFilterDateInput().trim();
        String keyword = view.getFilterKeywordInput().trim();

        if (!dateFilter.isEmpty() && !FormatUtil.isValidDate(dateFilter)) {
            view.showError("Filter date must use YYYY-MM-DD format.");
            return;
        }

        try {
            List<PriceRecord> filtered = priceRecordDAO.getFilteredPriceRecords(marketId, dateFilter, keyword);
            view.setPriceRecords(filtered);
        } catch (SQLException ex) {
            view.showError("Failed to filter prices: " + ex.getMessage());
        }
    }
}