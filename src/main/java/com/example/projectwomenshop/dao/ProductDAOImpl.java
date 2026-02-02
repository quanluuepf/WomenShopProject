package com.example.projectwomenshop.dao;

import com.example.projectwomenshop.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAOImpl implements ProductDAO {

    @Override
    public void addProduct(Product product) {
        String sqlProduct = "INSERT INTO products (name, purchase_price, sale_price, discount_price, stock_quantity, product_type) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sqlProduct, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPurchasePrice());
            pstmt.setDouble(3, product.getSalePrice());
            pstmt.setDouble(4, product.getDiscountPrice());
            pstmt.setInt(5, product.getStockQuantity());
            pstmt.setString(6, product.getProductType());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating product failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getInt(1));

                    if (product instanceof Clothing) {
                        String sqlClothing = "INSERT INTO clothing (product_id, size) VALUES (?, ?)";
                        try (PreparedStatement pstmtSpecific = conn.prepareStatement(sqlClothing)) {
                            pstmtSpecific.setInt(1, product.getId());
                            pstmtSpecific.setInt(2, ((Clothing) product).getSize());
                            pstmtSpecific.executeUpdate();
                        }
                    } else if (product instanceof Shoes) {
                        String sqlShoes = "INSERT INTO shoes (product_id, size) VALUES (?, ?)";
                        try (PreparedStatement pstmtSpecific = conn.prepareStatement(sqlShoes)) {
                            pstmtSpecific.setInt(1, product.getId());
                            pstmtSpecific.setInt(2, ((Shoes) product).getSize());
                            pstmtSpecific.executeUpdate();
                        }
                    }
                } else {
                    throw new SQLException("Creating product failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateProduct(Product product) {
        String sqlProduct = "UPDATE products SET name=?, purchase_price=?, sale_price=?, discount_price=?, stock_quantity=?, product_type=? WHERE id=?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sqlProduct)) {
            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPurchasePrice());
            pstmt.setDouble(3, product.getSalePrice());
            pstmt.setDouble(4, product.getDiscountPrice());
            pstmt.setInt(5, product.getStockQuantity());
            pstmt.setString(6, product.getProductType());
            pstmt.setInt(7, product.getId());
            pstmt.executeUpdate();

            if (product instanceof Clothing) {
                String sqlClothing = "UPDATE clothing SET size=? WHERE product_id=?";
                try (PreparedStatement pstmtSpecific = conn.prepareStatement(sqlClothing)) {
                    pstmtSpecific.setInt(1, ((Clothing) product).getSize());
                    pstmtSpecific.setInt(2, product.getId());
                    pstmtSpecific.executeUpdate();
                }
            } else if (product instanceof Shoes) {
                String sqlShoes = "UPDATE shoes SET size=? WHERE product_id=?";
                try (PreparedStatement pstmtSpecific = conn.prepareStatement(sqlShoes)) {
                    pstmtSpecific.setInt(1, ((Shoes) product).getSize());
                    pstmtSpecific.setInt(2, product.getId());
                    pstmtSpecific.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteProduct(int id) throws Exception {
        // Validation: Cannot delete if stock > 0
        Product p = getProductById(id);
        if (p != null && p.getStockQuantity() > 0) {
            throw new Exception("Product cannot be deleted: stock still available");
        }

        String sql = "DELETE FROM products WHERE id=?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.size as clothing_size, s.size as shoes_size " +
                "FROM products p " +
                "LEFT JOIN clothing c ON p.id = c.product_id " +
                "LEFT JOIN shoes s ON p.id = s.product_id";

        Connection conn = DBConnection.getInstance().getConnection();

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public List<Product> getProductsByCategory(String category) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.size as clothing_size, s.size as shoes_size " +
                "FROM products p " +
                "LEFT JOIN clothing c ON p.id = c.product_id " +
                "LEFT JOIN shoes s ON p.id = s.product_id " +
                "WHERE p.product_type = ?";

        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public Product getProductById(int id) {
        String sql = "SELECT p.*, c.size as clothing_size, s.size as shoes_size " +
                "FROM products p " +
                "LEFT JOIN clothing c ON p.id = c.product_id " +
                "LEFT JOIN shoes s ON p.id = s.product_id " +
                "WHERE p.id = ?";

        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Not found
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double purchasePrice = rs.getDouble("purchase_price");
        double salePrice = rs.getDouble("sale_price");
        double discountPrice = rs.getDouble("discount_price");
        int stockQuantity = rs.getInt("stock_quantity");
        String type = rs.getString("product_type");

        switch (type) {
            case "CLOTHING":
                int cSize = rs.getInt("clothing_size");
                return new Clothing(id, name, purchasePrice, salePrice, discountPrice, stockQuantity, cSize);
            case "SHOES":
                int sSize = rs.getInt("shoes_size");
                return new Shoes(id, name, purchasePrice, salePrice, discountPrice, stockQuantity, sSize);
            case "ACCESSORY":
            default:
                return new Accessory(id, name, purchasePrice, salePrice, discountPrice, stockQuantity);
        }
    }
}
