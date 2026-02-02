package com.example.projectwomenshop.model;

public abstract class Product {
    protected int id;
    protected String name;
    protected double purchasePrice;
    protected double salePrice;
    protected double discountPrice;
    protected int stockQuantity;

    public Product(int id, String name, double purchasePrice, double salePrice, double discountPrice,
            int stockQuantity) {
        this.id = id;
        this.name = name;
        this.purchasePrice = purchasePrice;
        this.salePrice = salePrice;
        this.discountPrice = discountPrice;
        this.stockQuantity = stockQuantity;
    }

    public Product(String name, double purchasePrice, double salePrice, int stockQuantity) {
        this(0, name, purchasePrice, salePrice, 0.0, stockQuantity);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
    }

    public double getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(double discountPrice) {
        this.discountPrice = discountPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public double getCurrentPrice() {
        return (discountPrice > 0) ? discountPrice : salePrice;
    }

    public abstract String getProductType();
}
