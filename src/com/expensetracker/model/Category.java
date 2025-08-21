package com.expensetracker.model;

import com.expensetracker.db.MySQLConnection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

public class Category extends DefaultCategory {

    public Category(String categoryName, String id, String userId, boolean isDefault) {
        super(categoryName, id, isDefault ? 0.0 : 1000.0, userId, null);
        setRemainder(calculateRemainingLimit());
    }

    public Category(String categoryName, String id, String userId, double limitAmount) {
        super(categoryName, id, limitAmount, userId, null);
        setRemainder(calculateRemainingLimit());
    }

    public Category(String categoryName, double limitAmount, String userId) {
        super(categoryName, null, limitAmount, userId, null);
        setRemainder(calculateRemainingLimit());
    }

    public Category(String categoryName, String userId) {
        this(categoryName, 0.0, userId);
    }

    @Override
    protected void setLimitAmount(double limitAmount) {
        super.setLimitAmount(limitAmount);
        setRemainder(calculateRemainingLimit());
    }

    @Override
    public void printSummary() {
        System.out.println("=== Category Summary ===");
        System.out.println("ID: " + getId());
        System.out.println("Name: " + getCategoryName());
        System.out.println("User: " + getUserId());
        System.out.println("Limit: $" + getLimitAmount());
        System.out.println("Total Expense: $" + getTotalExpense());
        System.out.println("Remaining Limit: $" + calculateRemainingLimit());
        System.out.println("Last Expense Date: " + (getLastExpenseDate() != null ? getLastExpenseDate() : "N/A"));
    }

    public void addExpense(double amount) {
        addExpense(amount, LocalDate.now());
    }

    public void addExpense(double amount, LocalDate date) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        double newTotal = getTotalExpense() + amount;
        setTotalExpense(newTotal);
        setRemainder(calculateRemainingLimit());
        setLastExpenseDate(date);
        System.out.println("Expense of $" + amount + " added to category '" + getCategoryName() + "'. Remaining: $" + getRemainder());
        if (getRemainder() < 0) {
            System.out.println("WARNING: You have exceeded the limit for category '" + getCategoryName() + "' by $" + Math.abs(getRemainder()));
        }
        save();
    }

    public void displayWarningIfLimitExceeded() {
        if (getTotalExpense() > getLimitAmount()) {
            System.out.println("Warning: Limit exceeded in category: " + getCategoryName());
        }
    }

    public void save() {
        String query;
        if (getId() == null) {
            setId(generateNextCategoryId());
            query = "INSERT INTO Category (id, category_name, limit_amount, last_expense_date, remainder, total_expense, user_id) VALUES ('" + getId() + "', '" + getCategoryName() + "', " + getLimitAmount() + ", " + (getLastExpenseDate() == null ? "NULL" : "'" + getLastExpenseDate() + "'") + ", " + getRemainder() + ", " + getTotalExpense() + ", '" + getUserId() + "')";
        } else {
            query = "UPDATE Category SET category_name = '" + getCategoryName() + "', limit_amount = " + getLimitAmount() + ", last_expense_date = " + (getLastExpenseDate() == null ? "NULL" : "'" + getLastExpenseDate() + "'") + ", remainder = " + getRemainder() + ", total_expense = " + getTotalExpense() + ", user_id = '" + getUserId() + "' WHERE id = '" + getId() + "'";
        }
        MySQLConnection.executeUpdate(query);
    }

    private static String generateNextCategoryId() {
        String query = "SELECT id FROM Category ORDER BY id DESC LIMIT 1";
        ResultSet rs = MySQLConnection.executeQuery(query);
        int max = 0;
        try {
            if (rs != null && rs.next()) {
                String lastId = rs.getString("id");
                max = Integer.parseInt(lastId.substring(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "C" + String.format("%07d", max + 1);
    }

    public static void addCategory(Scanner sc, String currentUserId) {
        System.out.print("Enter Category Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Limit Amount (0 for no limit, max 500): ");
        double limitAmount = sc.nextDouble();
        sc.nextLine(); // Consume newline

        Category newCategory = new Category(name, limitAmount, currentUserId);
        newCategory.save();
        System.out.println("Category '" + name + "' added successfully!");
    }

    public static void displayUserCategories(String userId) {
        boolean found = false;
        System.out.println("\n=== Categories for User ID: " + userId + " ===");
        String query = "SELECT * FROM Category WHERE user_id = '" + userId + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            while (rs != null && rs.next()) {
                System.out.println("Category ID: " + rs.getString("id"));
                System.out.println("Name: " + rs.getString("category_name"));
                System.out.println("Limit Amount: $" + rs.getDouble("limit_amount"));
                System.out.println("Total Expense: $" + rs.getDouble("total_expense"));
                System.out.println("Remainder: $" + rs.getDouble("remainder"));
                java.sql.Date sqlDate = rs.getDate("last_expense_date");
                if (sqlDate != null) {
                    System.out.println("Last Expense Date: " + sqlDate.toLocalDate());
                } else {
                    System.out.println("Last Expense Date: N/A");
                }
                System.out.println("-------------------------");
                found = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (!found) {
            System.out.println("No categories found for this user.");
        }
    }

    public static Category findCategoryById(String categoryId, String userId) {
        String query = "SELECT * FROM Category WHERE id = '" + categoryId + "' AND user_id = '" + userId + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            if (rs != null && rs.next()) {
                String name = rs.getString("category_name");
                double limit = rs.getDouble("limit_amount");
                String uId = rs.getString("user_id");
                java.sql.Date sqlDate = rs.getDate("last_expense_date");
                LocalDate date = sqlDate != null ? sqlDate.toLocalDate() : null;
                double total = rs.getDouble("total_expense");
                double rem = rs.getDouble("remainder");
                Category category = new Category(name, limit, uId);
                category.setId(categoryId);
                category.setLastExpenseDate(date);
                category.setTotalExpense(total);
                category.setRemainder(rem);
                return category;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void describeCategoryType() {
        System.out.println("Category: Concrete subclass with customizable limits and extra functionality.");
    }
}