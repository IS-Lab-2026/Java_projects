package com.mycompany.umutungolandtracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Plot {

    private int id;
    private String plotCode;
    private String ownerName;
    private String location;
    private double areaSqm;
    private BigDecimal totalPrice;
    private BigDecimal amountPaid;
    private String status;
    private LocalDate createdAt;

    public Plot() {
    }

    public Plot(int id, String plotCode, String ownerName, String location,
                double areaSqm, BigDecimal totalPrice, BigDecimal amountPaid,
                String status, LocalDate createdAt) {
        this.id = id;
        this.plotCode = plotCode;
        this.ownerName = ownerName;
        this.location = location;
        this.areaSqm = areaSqm;
        this.totalPrice = totalPrice;
        this.amountPaid = amountPaid;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlotCode() {
        return plotCode;
    }

    public void setPlotCode(String plotCode) {
        this.plotCode = plotCode;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getAreaSqm() {
        return areaSqm;
    }

    public void setAreaSqm(double areaSqm) {
        this.areaSqm = areaSqm;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public BigDecimal getBalance() {
        BigDecimal total = totalPrice != null ? totalPrice : BigDecimal.ZERO;
        BigDecimal paid = amountPaid != null ? amountPaid : BigDecimal.ZERO;
        return total.subtract(paid);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }
}
