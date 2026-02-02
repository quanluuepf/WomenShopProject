package com.example.projectwomenshop.model;

public class Accessory extends Product {

    public Accessory(int id, String name, double purchasePrice, double salePrice, double discountPrice,
            int stockQuantity) {
        super(id, name, purchasePrice, salePrice, discountPrice, stockQuantity);
    }

    public Accessory(String name, double purchasePrice, double salePrice, int stockQuantity) {
        super(name, purchasePrice, salePrice, stockQuantity);
    }

    @Override
    public String getProductType() {
        return "ACCESSORY";
    }
}
