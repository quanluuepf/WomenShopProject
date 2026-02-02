package com.example.projectwomenshop.service;

import com.example.projectwomenshop.dao.*;
import com.example.projectwomenshop.model.*;

import java.util.List;

public class WomenShopService {
    private ProductDAO productDAO;
    private FinancialsDAO financialsDAO;
    private Financials financials;

    public WomenShopService() {
        this.productDAO = new ProductDAOImpl();
        this.financialsDAO = new FinancialsDAO();
        this.financials = financialsDAO.getFinancials();
    }

    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    public List<Product> getProductsByCategory(String category) {
        if ("ALL".equalsIgnoreCase(category)) {
            return productDAO.getAllProducts();
        }
        return productDAO.getProductsByCategory(category.toUpperCase());
    }

    public void addProduct(Product product) {
        productDAO.addProduct(product);
    }

    public void updateProduct(Product product) {
        productDAO.updateProduct(product);
    }

    public void deleteProduct(Product product) throws Exception {
        productDAO.deleteProduct(product.getId());
    }

    public Financials getFinancials() {
        // Always refresh from DB or keep in sync
        return financialsDAO.getFinancials();
    }

    public void purchaseStock(Product product, int quantity) throws Exception {
        double cost = product.getPurchasePrice() * quantity;
        Financials currentFinancials = getFinancials();

        if (currentFinancials.getCapital() < cost) {
            throw new Exception("Insufficient budget");
        }

        // Update Financials
        currentFinancials.recordPurchase(cost);
        financialsDAO.updateFinancials(currentFinancials);

        // Update Product Stock
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productDAO.updateProduct(product);
    }

    public void sellProduct(Product product, int quantity) throws Exception {
        if (product.getStockQuantity() < quantity) {
            throw new Exception("Cannot sell more than available stock");
        }

        double price = product.getCurrentPrice();
        double revenue = price * quantity;
        Financials currentFinancials = getFinancials();

        // Update Financials
        currentFinancials.recordSale(revenue);
        financialsDAO.updateFinancials(currentFinancials);

        // Update Product Stock
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productDAO.updateProduct(product);
    }

    public void toggleDiscounts(boolean active) {
        List<Product> products = productDAO.getAllProducts();
        for (Product p : products) {
            if (active) {
                if (p instanceof Clothing) {
                    p.setDiscountPrice(p.getSalePrice() * 0.7); // 30% off
                } else if (p instanceof Shoes) {
                    p.setDiscountPrice(p.getSalePrice() * 0.8); // 20% off
                } else if (p instanceof Accessory) {
                    p.setDiscountPrice(p.getSalePrice() * 0.5); // 50% off
                }
            } else {
                p.setDiscountPrice(0.0);
            }
            productDAO.updateProduct(p);
        }
    }
}
