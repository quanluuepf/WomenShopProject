package com.example.projectwomenshop.model;

public class Financials {
    private double capital;
    private double totalRevenue;
    private double totalCost;

    public Financials(double capital, double totalRevenue, double totalCost) {
        this.capital = capital;
        this.totalRevenue = totalRevenue;
        this.totalCost = totalCost;
    }

    public double getCapital() {
        return capital;
    }

    public void setCapital(double capital) {
        this.capital = capital;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public void recordSale(double amount) {
        this.totalRevenue += amount;
        this.capital += amount;
    }

    public void recordPurchase(double amount) {
        this.totalCost += amount;
        this.capital -= amount;
    }
}
