package com.example.projectwomenshop.model;

public class Clothing extends Product {
    private int size;

    public Clothing(int id, String name, double purchasePrice, double salePrice, double discountPrice,
            int stockQuantity, int size) {
        super(id, name, purchasePrice, salePrice, discountPrice, stockQuantity);
        this.size = size;
    }

    public Clothing(String name, double purchasePrice, double salePrice, int stockQuantity, int size) {
        super(name, purchasePrice, salePrice, stockQuantity);
        this.size = size;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    @Override
    public String getProductType() {
        return "CLOTHING";
    }
}
