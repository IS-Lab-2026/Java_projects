package com.marketdecision.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.marketdecision.model.Market;
import com.marketdecision.model.PriceEntry;
import com.marketdecision.model.Product;

public class BasketPlanner {

    public record MarketPlan(
            List<Market> marketsUsed,
            Map<Product, Market> chosenMarketByProduct,
            BigDecimal goodsCost,
            BigDecimal transportCost,
            BigDecimal totalCost,
            List<String> missingProducts
    ) {}

    private final UnitConverter converter;
    private final CostCalculator calculator;

    public BasketPlanner(UnitConverter converter, CostCalculator calculator) {
        this.converter = Objects.requireNonNull(converter, "converter must not be null");
        this.calculator = Objects.requireNonNull(calculator, "calculator must not be null");
    }

    /**
     * Ranks every market that can supply the full basket (plus reports any missing items
     * per market in the returned plan if incomplete).
     */
    public List<MarketPlan> rankSingleMarketPlans(
            Map<Product, BigDecimal> basketKg,
            List<PriceEntry> entries
    ) {
        Objects.requireNonNull(basketKg, "basketKg must not be null");
        Objects.requireNonNull(entries, "entries must not be null");

        Map<Market, Map<Product, BigDecimal>> bestPriceByMarket = indexBestPricePerMarket(entries);
        List<MarketPlan> plans = new ArrayList<>();

        for (Map.Entry<Market, Map<Product, BigDecimal>> marketEntry : bestPriceByMarket.entrySet()) {
            Market market = marketEntry.getKey();
            Map<Product, BigDecimal> prices = marketEntry.getValue();

            BigDecimal goodsCost = BigDecimal.ZERO;
            Map<Product, Market> chosen = new LinkedHashMap<>();
            List<String> missing = new ArrayList<>();

            for (Map.Entry<Product, BigDecimal> req : basketKg.entrySet()) {
                Product product = req.getKey();
                BigDecimal qtyKg = req.getValue();
                BigDecimal unitPrice = prices.get(product);
                if (unitPrice == null) {
                    missing.add(product.getName() + " (" + product.getGrade().getLabel() + ")");
                    continue;
                }
                chosen.put(product, market);
                goodsCost = goodsCost.add(calculator.calculateGoodsCost(unitPrice, qtyKg));
            }

            BigDecimal transport = market.getTransportCost().setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = goodsCost.add(transport).setScale(2, RoundingMode.HALF_UP);

            plans.add(new MarketPlan(
                    List.of(market),
                    chosen,
                    goodsCost.setScale(2, RoundingMode.HALF_UP),
                    transport,
                    total,
                    missing
            ));
        }

        plans.sort(Comparator
                .comparing((MarketPlan p) -> !p.missingProducts().isEmpty())
                .thenComparing(MarketPlan::totalCost));
        return plans;
    }

    /**
     * Picks the lowest price/kg market per item and adds transport once per distinct market.
     */
    public MarketPlan planSplitBasket(
            Map<Product, BigDecimal> basketKg,
            List<PriceEntry> entries
    ) {
        Objects.requireNonNull(basketKg, "basketKg must not be null");
        Objects.requireNonNull(entries, "entries must not be null");

        BigDecimal goodsCost = BigDecimal.ZERO;
        Map<Product, Market> chosen = new LinkedHashMap<>();
        Set<Market> distinctMarkets = new HashSet<>();
        List<String> missing = new ArrayList<>();

        for (Map.Entry<Product, BigDecimal> req : basketKg.entrySet()) {
            Product product = req.getKey();
            BigDecimal qtyKg = req.getValue();

            PriceEntry bestEntry = null;
            BigDecimal bestPrice = null;

            for (PriceEntry entry : entries) {
                if (!entry.getProduct().equals(product)) {
                    continue;
                }
                BigDecimal normalized = converter.toPricePerKg(entry);
                if (bestPrice == null || normalized.compareTo(bestPrice) < 0) {
                    bestPrice = normalized;
                    bestEntry = entry;
                }
            }

            if (bestEntry == null) {
                missing.add(product.getName() + " (" + product.getGrade().getLabel() + ")");
                continue;
            }

            Market chosenMarket = bestEntry.getMarket();
            chosen.put(product, chosenMarket);
            distinctMarkets.add(chosenMarket);
            goodsCost = goodsCost.add(calculator.calculateGoodsCost(bestPrice, qtyKg));
        }

        BigDecimal transportCost = BigDecimal.ZERO;
        for (Market m : distinctMarkets) {
            transportCost = transportCost.add(m.getTransportCost());
        }
        transportCost = transportCost.setScale(2, RoundingMode.HALF_UP);
        goodsCost = goodsCost.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCost = goodsCost.add(transportCost).setScale(2, RoundingMode.HALF_UP);

        return new MarketPlan(
                new ArrayList<>(distinctMarkets),
                chosen,
                goodsCost,
                transportCost,
                totalCost,
                missing
        );
    }

    private Map<Market, Map<Product, BigDecimal>> indexBestPricePerMarket(List<PriceEntry> entries) {
        Map<Market, Map<Product, BigDecimal>> index = new HashMap<>();
        for (PriceEntry entry : entries) {
            BigDecimal normalized = converter.toPricePerKg(entry);
            Map<Product, BigDecimal> productMap =
                    index.computeIfAbsent(entry.getMarket(), k -> new HashMap<>());
            productMap.merge(entry.getProduct(), normalized, BigDecimal::min);
        }
        return index;
    }
}