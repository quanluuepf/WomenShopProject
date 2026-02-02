package com.example.projectwomenshop.dao;

import com.example.projectwomenshop.model.Financials;
import java.sql.*;

public class FinancialsDAO {

    public Financials getFinancials() {
        String sql = "SELECT * FROM financials WHERE id = 1";
        Connection conn = DBConnection.getInstance().getConnection();

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                double capital = rs.getDouble("capital");
                double revenue = rs.getDouble("total_revenue");
                double cost = rs.getDouble("total_cost");
                return new Financials(capital, revenue, cost);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Financials(30000.0, 0.0, 0.0); // Default fallback
    }

    public void updateFinancials(Financials financials) {
        String sql = "UPDATE financials SET capital=?, total_revenue=?, total_cost=? WHERE id=1";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, financials.getCapital());
            pstmt.setDouble(2, financials.getTotalRevenue());
            pstmt.setDouble(3, financials.getTotalCost());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
