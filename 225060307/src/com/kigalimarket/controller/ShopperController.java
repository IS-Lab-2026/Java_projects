package com.kigalimarket.controller;

import com.kigalimarket.dao.MarketDAO;
import com.kigalimarket.dao.PriceRecordDAO;
import com.kigalimarket.dao.PriceRecordDAO.PriceChangeRow;
import com.kigalimarket.dao.ProductDAO;
import com.kigalimarket.model.Market;
import com.kigalimarket.model.PriceRecord;
import com.kigalimarket.model.Product;
import com.kigalimarket.model.ShoppingItem;
import com.kigalimarket.util.FormatUtil;
import com.kigalimarket.view.ShopperDashboardView;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShopperController {

    private static class MarketBasketResult {
        final Market market;
        final int pricedCount;
        final int totalItems;
        final double totalCost;
        final List<String> missingNames;

        MarketBasketResult(Market market, int pricedCount, int totalItems,
                           double totalCost, List<String> missingNames) {
            this.market = market;
            this.pricedCount = pricedCount;
            this.totalItems = totalItems;
            this.totalCost = totalCost;
            this.missingNames = missingNames;
        }

        boolean isComplete() {
            return pricedCount == totalItems && totalItems > 0;
        }
    }

    private final ShopperDashboardView view;
    private final MarketDAO marketDAO;
    private final ProductDAO productDAO;
    private final PriceRecordDAO priceRecordDAO;
    private final Runnable onLogout;
    private final List<ShoppingItem> shoppingList = new ArrayList<>();

    public ShopperController(ShopperDashboardView view,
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
        loadInitialData();
    }

    private void bindEvents() {
        view.addLogoutListener(e -> {
            view.dispose();
            onLogout.run();
        });
        view.addRefreshListener(e -> loadInitialData());

        view.addSearchListener(e -> handleSearch());
        view.addResetSearchListener(e -> {
            view.resetSearchInputs();
            handleSearch();
        });
        view.addProductSelectionListener(this::handleCompareSelectedProduct);

        view.addLoadHistoryListener(e -> handleLoadHistory());

        view.addAddToListListener(e -> handleAddToShoppingList());
        view.addRemoveFromListListener(e -> handleRemoveFromShoppingList());
        view.addClearListListener(e -> handleClearShoppingList());
        view.addCalculateBestMarketListener(e -> handleCalculateBestMarket());

        view.addGenerateReportListener(e -> refreshReports());
    }

    private void loadInitialData() {
        try {
            List<Market> markets = marketDAO.getAllMarkets();
            List<Product> products = productDAO.getAllProducts();
            List<String> categories = productDAO.getDistinctCategories();

            view.setMarkets(markets);
            view.setCategories(categories);
            view.setAllProductsForDropdowns(products);
            view.setSearchResults(products);
            view.setPriceComparison(null, List.of());
            refreshReports();
        } catch (SQLException ex) {
            view.showError("Failed to load market data: " + ex.getMessage());
        }
    }

    private void handleSearch() {
        String keyword = view.getSearchKeyword();
        String category = view.getSelectedCategory();

        try {
            List<Product> results = productDAO.searchProducts(keyword, category);
            view.setSearchResults(results);
            view.setPriceComparison(null, List.of());
        } catch (SQLException ex) {
            view.showError("Search failed: " + ex.getMessage());
        }
    }

    private void handleCompareSelectedProduct() {
        Product product = view.getSelectedCompareProduct();
        if (product == null) {
            return;
        }
        try {
            List<PriceRecord> latestPrices = priceRecordDAO.getLatestPricesByProduct(product.getProductId());
            view.setPriceComparison(product, latestPrices);
        } catch (SQLException ex) {
            view.showError("Failed to compare prices: " + ex.getMessage());
        }
    }

    private void handleLoadHistory() {
        Product product = view.getSelectedHistoryProduct();
        if (product == null) {
            view.showError("Please select a product first.");
            return;
        }
        Integer marketId = view.getSelectedHistoryMarketId();

        try {
            List<PriceRecord> history = priceRecordDAO.getPriceHistory(product.getProductId(), marketId);
            String trend = priceRecordDAO.calculateTrend(history);
            view.setPriceHistory(history, trend);
        } catch (SQLException ex) {
            view.showError("Failed to load price history: " + ex.getMessage());
        }
    }

    private void handleAddToShoppingList() {
        Product product = view.getSelectedBasketProduct();
        if (product == null) {
            view.showError("No products available yet. Ask Admin to add products first.");
            return;
        }
        Double quantity = FormatUtil.parsePositiveDouble(view.getBasketQuantityInput());
        if (quantity == null) {
            view.showError("Please enter a valid positive quantity (e.g., 1, 2.5, 5).");
            return;
        }

        boolean merged = false;
        for (ShoppingItem item : shoppingList) {
            if (item.getProduct().getProductId() == product.getProductId()) {
                item.setQuantity(item.getQuantity() + quantity);
                merged = true;
                break;
            }
        }
        if (!merged) {
            shoppingList.add(new ShoppingItem(product, quantity));
        }

        view.setShoppingListItems(shoppingList);
        view.resetBasketQuantity();
    }

    private void handleRemoveFromShoppingList() {
        int selectedIndex = view.getSelectedShoppingListRow();
        if (selectedIndex < 0 || selectedIndex >= shoppingList.size()) {
            view.showError("Select an item in your shopping list first to remove it.");
            return;
        }
        shoppingList.remove(selectedIndex);
        view.setShoppingListItems(shoppingList);
    }

    private void handleClearShoppingList() {
        shoppingList.clear();
        view.setShoppingListItems(shoppingList);
        view.setShoppingListComparison(
                List.of(),
                "Add items and quantities, then click 'Find Cheapest Market'.",
                false
        );
    }

    private void handleCalculateBestMarket() {
        if (shoppingList.isEmpty()) {
            view.showError("Your shopping list is empty. Add at least one item first.");
            return;
        }

        try {
            List<Market> markets = marketDAO.getAllMarkets();
            if (markets.isEmpty()) {
                view.showError("No markets found in the database.");
                return;
            }

            List<MarketBasketResult> results = new ArrayList<>();
            for (Market market : markets) {
                int priced = 0;
                double total = 0.0;
                List<String> missing = new ArrayList<>();

                for (ShoppingItem item : shoppingList) {
                    Double latestPrice = priceRecordDAO.getLatestPrice(item.getProduct().getProductId(), market.getMarketId());
                    if (latestPrice != null) {
                        priced++;
                        total += latestPrice * item.getQuantity();
                    } else {
                        missing.add(item.getProduct().getName());
                    }
                }
                results.add(new MarketBasketResult(market, priced, shoppingList.size(), total, missing));
            }

            // Sort complete markets first (cheapest total first), then partial markets by most items priced
            results.sort((a, b) -> {
                if (a.isComplete() != b.isComplete()) {
                    return a.isComplete() ? -1 : 1;
                }
                if (a.isComplete() && b.isComplete()) {
                    return Double.compare(a.totalCost, b.totalCost);
                }
                int countCmp = Integer.compare(b.pricedCount, a.pricedCount);
                return countCmp != 0 ? countCmp : Double.compare(a.totalCost, b.totalCost);
            });

            List<Object[]> tableRows = new ArrayList<>();
            MarketBasketResult bestComplete = results.get(0).isComplete() ? results.get(0) : null;

            for (MarketBasketResult res : results) {
                String status;
                if (bestComplete != null && res.market.getMarketId() == bestComplete.market.getMarketId()) {
                    status = "BEST MARKET";
                } else if (res.isComplete() && bestComplete != null) {
                    status = "+" + FormatUtil.formatNumber(res.totalCost - bestComplete.totalCost) + " RWF higher";
                } else if (res.pricedCount == 0) {
                    status = "No prices";
                } else {
                    status = "Incomplete";
                }

                String missingText = res.missingNames.isEmpty() ? "None" : String.join(", ", res.missingNames);
                tableRows.add(new Object[]{
                    res.market.getName(),
                    res.market.getLocation(),
                    res.pricedCount + " / " + res.totalItems,
                    res.pricedCount > 0 ? FormatUtil.formatRwf(res.totalCost) : "—",
                    missingText,
                    status
                });
            }

            if (bestComplete != null) {
                view.setShoppingListComparison(
                        tableRows,
                        "Best Market for Whole List: " + bestComplete.market.getName() + " — Total " + FormatUtil.formatRwf(bestComplete.totalCost),
                        true
                );
            } else {
                view.setShoppingListComparison(
                        tableRows,
                        "No single market has prices for every item yet — partial totals shown below.",
                        false
                );
            }
        } catch (SQLException ex) {
            view.showError("Failed to compare shopping list totals: " + ex.getMessage());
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
}