package com.profitline.model;

import java.math.BigDecimal;

public class FinancialSummary {

    private final BigDecimal revenue;
    private final BigDecimal cogs;
    private final BigDecimal expenses;
    private final int lowStockCount;

    public FinancialSummary(BigDecimal revenue,
                            BigDecimal cogs,
                            BigDecimal expenses,
                            int lowStockCount) {

        this.revenue = revenue == null
                ? BigDecimal.ZERO : revenue;

        this.cogs = cogs == null
                ? BigDecimal.ZERO : cogs;

        this.expenses = expenses == null
                ? BigDecimal.ZERO : expenses;

        this.lowStockCount = lowStockCount;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public BigDecimal getCostOfGoodsSold() {
        return cogs;
    }

    public BigDecimal getExpenses() {
        return expenses;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public BigDecimal getGrossProfit() {
        return revenue.subtract(cogs);
    }

    public BigDecimal getNetProfit() {
        return getGrossProfit().subtract(expenses);
    }
}