package com.expensetracker.model;

import java.time.LocalDate;

public abstract class DefaultCategory {
    private String id;
    private String categoryName;
    private double limitAmount;
    private String userId;
    private LocalDate lastExpenseDate;
    private double remainder;
    private double totalExpense;

    public DefaultCategory(String categoryName, String id, double limitAmount, String userId, LocalDate lastExpenseDate) {
        setId(id);
        setCategoryName(categoryName);
        setLimitAmount(limitAmount);
        setUserId(userId);
        setLastExpenseDate(lastExpenseDate);
        setRemainder(0.0);
        setTotalExpense(0.0);
    }

    // Getters and Setters with validation
    public String getId() { return (id == null || id.trim().isEmpty()) ? "No ID Assigned" : id; }
    protected void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        this.id = id;
    }

    public String getCategoryName() { return (categoryName == null || categoryName.trim().isEmpty()) ? "Unnamed Category" : categoryName; }
    protected void setCategoryName(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be null or empty.");
        }
        this.categoryName = categoryName;
    }

    public double getLimitAmount() { return Math.max(limitAmount, 0.0); }
    protected void setLimitAmount(double limitAmount) {
        if (limitAmount < 0 || limitAmount > 500) { // Enforce <= 500 constraint
            throw new IllegalArgumentException("Limit amount must be between 0 and 500.");
        }
        this.limitAmount = limitAmount;
    }

    public String getUserId() { return (userId == null || userId.trim().isEmpty()) ? "Unknown User" : userId; }
    protected void setUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty.");
        }
        this.userId = userId;
    }

    public LocalDate getLastExpenseDate() { return lastExpenseDate; }
    protected void setLastExpenseDate(LocalDate lastExpenseDate) { this.lastExpenseDate = lastExpenseDate; }

    public double getRemainder() { return remainder; } // Allow negative
    protected void setRemainder(double remainder) { this.remainder = remainder; }

    public double getTotalExpense() { return Math.max(totalExpense, 0.0); }
    protected void setTotalExpense(double totalExpense) {
        if (totalExpense < 0) {
            throw new IllegalArgumentException("Total expense cannot be negative.");
        }
        this.totalExpense = totalExpense;
    }

    public abstract void printSummary();

    public double calculateRemainingLimit() {
        return getLimitAmount() - getTotalExpense();
    }

    @Override
    public String toString() {
        return "DefaultCategory [id=" + getId() + ", categoryName=" + getCategoryName() +
               ", limitAmount=" + getLimitAmount() + ", userId=" + getUserId() +
               ", lastExpenseDate=" + getLastExpenseDate() + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DefaultCategory other = (DefaultCategory) obj;
        return this.getId().equals(other.getId()) &&
               this.getCategoryName().equals(other.getCategoryName()) &&
               this.getUserId().equals(other.getUserId()) &&
               Double.compare(this.getLimitAmount(), other.getLimitAmount()) == 0 &&
               Double.compare(this.getTotalExpense(), other.getTotalExpense()) == 0 &&
               Double.compare(this.getRemainder(), other.getRemainder()) == 0 &&
               (this.getLastExpenseDate() == null ? other.getLastExpenseDate() == null : this.getLastExpenseDate().equals(other.getLastExpenseDate()));
    }

    public static void describeCategoryType() {
        System.out.println("DefaultCategory: Abstract general category for managing expenses.");
    }
}