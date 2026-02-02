package com.example.projectwomenshop.dao;

import com.example.projectwomenshop.model.Product;
import java.util.List;

public interface ProductDAO {
    void addProduct(Product product);

    void updateProduct(Product product);

    void deleteProduct(int id) throws Exception;

    List<Product> getAllProducts();

    List<Product> getProductsByCategory(String category);

    Product getProductById(int id);
}
