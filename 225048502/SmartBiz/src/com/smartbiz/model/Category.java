
package com.smartbiz.model;

public class Category {
    private int categoryId;
    private String categoryName, transactionType;
    public Category() {}
    public Category(int id, String name, String type){categoryId=id;categoryName=name;transactionType=type;}
    public int getCategoryId(){return categoryId;} public void setCategoryId(int v){categoryId=v;}
    public String getCategoryName(){return categoryName;} public void setCategoryName(String v){categoryName=v;}
    public String getTransactionType(){return transactionType;} public void setTransactionType(String v){transactionType=v;}
    @Override public String toString(){return categoryName;}
}
