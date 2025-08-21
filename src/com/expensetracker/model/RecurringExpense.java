package com.expensetracker.model;

import com.expensetracker.db.MySQLConnection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

public class RecurringExpense {
    private String id;
    private double amount;
    private String frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private String userId;
    private String categoryId;

    public RecurringExpense(double amount, String frequency, LocalDate startDate, LocalDate endDate, String userId, String categoryId) {
        setAmount(amount);
        setFrequency(frequency);
        setStartDate(startDate);
        setEndDate(endDate);
        setUserId(userId);
        setCategoryId(categoryId);
    }

    public RecurringExpense(double amount, String frequency, LocalDate startDate, String userId, String categoryId) {
        this(amount, frequency, startDate, null, userId, categoryId);
    }

    // Getters and Setters
    public String getId() { return id; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        this.amount = amount;
    }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) {
        if (!frequency.matches("^(daily|weekly|monthly|yearly)$")) {
            throw new IllegalArgumentException("Frequency must be daily, weekly, monthly, or yearly");
        }
        this.frequency = frequency;
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) {
        if (startDate == null) throw new IllegalArgumentException("Start date cannot be null");
        this.startDate = startDate;
    }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        this.endDate = endDate;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) throw new IllegalArgumentException("User ID cannot be null");
        this.userId = userId;
    }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) throw new IllegalArgumentException("Category ID cannot be null");
        this.categoryId = categoryId;
    }

    public void save() {
        String query;
        if (id == null) {
            id = generateNextRecurringExpenseId();
            query = "INSERT INTO RecurringExpense (id, amount, frequency, start_date, end_date, user_id, category_id) VALUES ('" + id + "', " + amount + ", '" + frequency + "', '" + startDate + "', " + (endDate == null ? "NULL" : "'" + endDate + "'") + ", '" + userId + "', '" + categoryId + "')";
        } else {
            query = "UPDATE RecurringExpense SET amount = " + amount + ", frequency = '" + frequency + "', start_date = '" + startDate + "', end_date = " + (endDate == null ? "NULL" : "'" + endDate + "'") + ", user_id = '" + userId + "', category_id = '" + categoryId + "' WHERE id = '" + id + "'";
        }
        MySQLConnection.executeUpdate(query);
    }

    private static String generateNextRecurringExpenseId() {
        String query = "SELECT id FROM RecurringExpense ORDER BY id DESC LIMIT 1";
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
        return "R" + String.format("%07d", max + 1);
    }

    public static void addRecurringExpense(Scanner sc, String currentUserId) {
        System.out.print("Enter Recurring Expense Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        System.out.print("Enter Frequency (daily, weekly, monthly, yearly): ");
        String frequency = sc.nextLine();

        System.out.print("Enter Start Date (YYYY-MM-DD): ");
        String startDateString = sc.nextLine();
        LocalDate startDate;
        try {
            startDate = LocalDate.parse(startDateString);
        } catch (Exception e) {
            System.out.println("Invalid date format. Using today's date for start.");
            startDate = LocalDate.now();
        }

        System.out.print("Enter End Date (YYYY-MM-DD, leave blank if ongoing): ");
        String endDateString = sc.nextLine();
        LocalDate endDate = null;
        if (!endDateString.isEmpty()) {
            try {
                endDate = LocalDate.parse(endDateString);
                if (endDate.isBefore(startDate)) {
                    System.out.println("Invalid end date. Setting to null.");
                    endDate = null;
                }
            } catch (Exception e) {
                System.out.println("Invalid date format. No end date set.");
            }
        }

        System.out.print("Enter Category ID (e.g., C0000001): ");
        String categoryId = sc.nextLine();

        Category category = Category.findCategoryById(categoryId, currentUserId);
        if (category == null) {
            System.out.println("Invalid Category ID or category does not belong to you. Recurring Expense not added.");
            return;
        }

        RecurringExpense newRecurring = new RecurringExpense(amount, frequency, startDate, endDate, currentUserId, categoryId);
        newRecurring.save();
        System.out.println("Recurring Expense added successfully!");
    }

    public static void displayUserRecurringExpenses(String userId) {
        boolean found = false;
        System.out.println("\n=== Recurring Expenses for User ID: " + userId + " ===");
        String query = "SELECT * FROM RecurringExpense WHERE user_id = '" + userId + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            while (rs != null && rs.next()) {
                System.out.println("Recurring Expense ID: " + rs.getString("id"));
                System.out.println("Amount: $" + rs.getDouble("amount"));
                System.out.println("Frequency: " + rs.getString("frequency"));
                System.out.println("Start Date: " + rs.getDate("start_date").toLocalDate());
                java.sql.Date sqlEndDate = rs.getDate("end_date");
                if (sqlEndDate != null) {
                    System.out.println("End Date: " + sqlEndDate.toLocalDate());
                } else {
                    System.out.println("End Date: Ongoing");
                }
                System.out.println("Category ID: " + rs.getString("category_id"));
                System.out.println("---------------------");
                found = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (!found) {
            System.out.println("No recurring expenses recorded for this user.");
        }
    }
}