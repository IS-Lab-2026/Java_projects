
package com.smartbiz.model;

import java.math.BigDecimal;

public class FinancialSummary {
    private BigDecimal totalSales=BigDecimal.ZERO, cogs=BigDecimal.ZERO, operatingExpenses=BigDecimal.ZERO;
    public BigDecimal getTotalSales(){return totalSales;} public void setTotalSales(BigDecimal v){totalSales=nz(v);}
    public BigDecimal getCogs(){return cogs;} public void setCogs(BigDecimal v){cogs=nz(v);}
    public BigDecimal getOperatingExpenses(){return operatingExpenses;} public void setOperatingExpenses(BigDecimal v){operatingExpenses=nz(v);}
    public BigDecimal getProfitLoss(){return totalSales.subtract(cogs.add(operatingExpenses));}
    private BigDecimal nz(BigDecimal v){return v==null?BigDecimal.ZERO:v;}
}
