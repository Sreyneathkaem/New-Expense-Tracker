package com.expensetracker.model;

import com.expensetracker.db.MySQLConnection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

public class Expense extends DefaultExpense {

    private static double grandTotalExpense = 0.0;

    public Expense(String id, String categoryId, String userId, double amount, String note, LocalDate expenseDate) {
        super(id, categoryId, userId, amount, note, expenseDate);
        grandTotalExpense += amount;
    }

    public Expense(String categoryId, String userId, double amount, String note, LocalDate expenseDate) {
        this(null, categoryId, userId, amount, note, expenseDate);
    }

    public Expense(LocalDate expenseDate, double amount, String userId, String categoryId, String note) {
        this(categoryId, userId, amount, note, expenseDate);
    }

    public Expense(LocalDate expenseDate, double amount, String userId, String categoryId) {
        this(expenseDate, amount, userId, categoryId, "");
    }

    @Override
    public void printSummary() {
        System.out.println("=== Expense Summary ===");
        System.out.println("ID: " + getId());
        System.out.println("CategoryID: " + getCategoryId());
        System.out.println("UserID: " + getUserId());
        System.out.println("Amount: $" + getAmount());
        System.out.println("Note: " + getNote());
        System.out.println("Date: " + getExpenseDate());
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    public void save() {
        String query;
        if (getId() == null) {
            setId(generateNextExpenseId());
            query = "INSERT INTO Expense (id, expense_date, amount, note, user_id, category_id) VALUES ('" + getId() + "', '" + getExpenseDate() + "', " + getAmount() + ", '" + getNote() + "', '" + getUserId() + "', '" + getCategoryId() + "')";
        } else {
            query = "UPDATE Expense SET expense_date = '" + getExpenseDate() + "', amount = " + getAmount() + ", note = '" + getNote() + "', user_id = '" + getUserId() + "', category_id = '" + getCategoryId() + "' WHERE id = '" + getId() + "'";
        }
        MySQLConnection.executeUpdate(query);
    }

    private static String generateNextExpenseId() {
        String query = "SELECT id FROM Expense ORDER BY id DESC LIMIT 1";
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
        return "E" + String.format("%07d", max + 1);
    }

    public static void addExpense(Scanner sc, String currentUserId) {
        System.out.print("Enter Expense Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        System.out.print("Enter Category ID (e.g., C0000001): ");
        String categoryId = sc.nextLine();

        Category category = Category.findCategoryById(categoryId, currentUserId);
        if (category == null) {
            System.out.println("Invalid Category ID or category does not belong to you. Expense not added.");
            return;
        }

        System.out.print("Enter Expense Date (YYYY-MM-DD): ");
        String dateString = sc.nextLine();
        LocalDate expenseDate;
        try {
            expenseDate = LocalDate.parse(dateString);
        } catch (Exception e) {
            System.out.println("Invalid date format. Using today's date.");
            expenseDate = LocalDate.now();
        }

        System.out.print("Enter Note (optional): ");
        String note = sc.nextLine();

        Expense newExpense = new Expense(expenseDate, amount, currentUserId, categoryId, note);
        newExpense.save();
        category.addExpense(amount);
        System.out.println("Expense added successfully!");
    }

    public static void displayUserExpenses(String userId) {
        boolean found = false;
        double userTotalExpense = 0.0;
        System.out.println("\n=== Expenses for User ID: " + userId + " ===");
        String query = "SELECT * FROM Expense WHERE user_id = '" + userId + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            while (rs != null && rs.next()) {
                System.out.println("Expense ID: " + rs.getString("id"));
                System.out.println("Date: " + rs.getDate("expense_date").toLocalDate());
                System.out.println("Amount: $" + rs.getDouble("amount"));
                System.out.println("Category ID: " + rs.getString("category_id"));
                System.out.println("Note: " + rs.getString("note"));
                System.out.println("---------------------");
                userTotalExpense += rs.getDouble("amount");
                found = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (!found) {
            System.out.println("No expenses recorded for this user.");
        } else {
            System.out.println("Total Expenses for this user: $" + userTotalExpense);
        }
    }

    public static double getGrandTotalExpense() {
        String query = "SELECT SUM(amount) FROM Expense";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            if (rs != null && rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}