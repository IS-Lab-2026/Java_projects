package com.marketdecision;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.marketdecision.model.Market;
import com.marketdecision.model.PriceEntry;
import com.marketdecision.model.Product;
import com.marketdecision.repository.MySqlPriceRepository;
import com.marketdecision.service.BasketPlanner;
import com.marketdecision.service.CostCalculator;
import com.marketdecision.service.PriceValidator;
import com.marketdecision.service.UnitConverter;

public class Main {
    public static void main(String[] args) {
        MySqlPriceRepository repository = new MySqlPriceRepository();
        UnitConverter converter = new UnitConverter();
        CostCalculator calculator = new CostCalculator();
        PriceValidator validator = new PriceValidator(48L, new BigDecimal("0.40"));
        BasketPlanner planner = new BasketPlanner(converter, calculator);

        List<PriceEntry> entries;
        try {
            entries = repository.findAllPriceEntries();
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            System.err.println("Check that XAMPP MySQL is running and market_decision_db is seeded.");
            return;
        }

        if (entries.isEmpty()) {
            System.out.println("No price entries found in market_decision_db.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        System.out.println("=== 1. STANDARDIZED PRICES & VALIDATION ===");
        Map<Product, List<BigDecimal>> pricesByProduct = entries.stream()
                .collect(Collectors.groupingBy(
                        PriceEntry::getProduct,
                        Collectors.mapping(converter::toPricePerKg, Collectors.toList())
                ));

        for (PriceEntry entry : entries) {
            BigDecimal pricePerKg = converter.toPricePerKg(entry);
            List<BigDecimal> peers = pricesByProduct.getOrDefault(entry.getProduct(), List.of());
            PriceValidator.ValidationReport report =
                    validator.validate(entry, peers, now, converter);

            System.out.printf(
                    "%s | %s | %s (%s) | %s/kg | Flags: %s | %s%n",
                    entry.getId(),
                    entry.getMarket().getName(),
                    entry.getProduct().getName(),
                    entry.getProduct().getGrade().getLabel(),
                    pricePerKg,
                    report.flags(),
                    report.reason()
            );
        }

        // Build a sample shopping basket from the products present in DB
        Map<Product, BigDecimal> basket = new LinkedHashMap<>();
        List<Product> distinctProducts = new ArrayList<>(pricesByProduct.keySet());
        for (Product p : distinctProducts) {
            basket.put(p, new BigDecimal("10")); // 10 kg each for quick testing
        }

        System.out.println("\n=== 2. SINGLE-MARKET PLANS (RANKED) ===");
        List<BasketPlanner.MarketPlan> singlePlans = planner.rankSingleMarketPlans(basket, entries);
        int rank = 1;
        for (BasketPlanner.MarketPlan plan : singlePlans) {
            String marketName = plan.marketsUsed().isEmpty()
                    ? "None"
                    : plan.marketsUsed().get(0).getName();
            System.out.printf(
                    "#%d %s -> Goods: %s | Transport: %s | Total: %s | Missing: %s%n",
                    rank++,
                    marketName,
                    plan.goodsCost(),
                    plan.transportCost(),
                    plan.totalCost(),
                    plan.missingProducts()
            );
        }

        System.out.println("\n=== 3. SPLIT-MARKET PLAN ===");
        BasketPlanner.MarketPlan splitPlan = planner.planSplitBasket(basket, entries);
        System.out.printf(
                "Markets: %s | Goods: %s | Transport: %s | Total: %s | Missing: %s%n",
                splitPlan.marketsUsed().stream().map(Market::getName).toList(),
                splitPlan.goodsCost(),
                splitPlan.transportCost(),
                splitPlan.totalCost(),
                splitPlan.missingProducts()
        );
    }
}