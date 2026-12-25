
package com.smartbiz.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {
    private int transactionId, categoryId, quantity;
    private String referenceNo, transactionType, categoryName, itemOrDescription, paymentMethod, notes;
    private LocalDate transactionDate;
    private BigDecimal unitPrice, totalAmount;

    public Transaction() {}
    public Transaction(int transactionId, String referenceNo, LocalDate transactionDate, String transactionType,
            int categoryId, String categoryName, String itemOrDescription, int quantity,
            BigDecimal unitPrice, BigDecimal totalAmount, String paymentMethod, String notes) {
        this.transactionId=transactionId; this.referenceNo=referenceNo; this.transactionDate=transactionDate;
        this.transactionType=transactionType; this.categoryId=categoryId; this.categoryName=categoryName;
        this.itemOrDescription=itemOrDescription; this.quantity=quantity; this.unitPrice=unitPrice;
        this.totalAmount=totalAmount; this.paymentMethod=paymentMethod; this.notes=notes;
    }
    public int getTransactionId(){return transactionId;} public void setTransactionId(int v){transactionId=v;}
    public int getCategoryId(){return categoryId;} public void setCategoryId(int v){categoryId=v;}
    public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
    public String getReferenceNo(){return referenceNo;} public void setReferenceNo(String v){referenceNo=v;}
    public String getTransactionType(){return transactionType;} public void setTransactionType(String v){transactionType=v;}
    public String getCategoryName(){return categoryName;} public void setCategoryName(String v){categoryName=v;}
    public String getItemOrDescription(){return itemOrDescription;} public void setItemOrDescription(String v){itemOrDescription=v;}
    public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    public LocalDate getTransactionDate(){return transactionDate;} public void setTransactionDate(LocalDate v){transactionDate=v;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal v){unitPrice=v;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
}
