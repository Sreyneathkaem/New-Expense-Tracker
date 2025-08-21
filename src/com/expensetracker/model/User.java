package com.expensetracker.model;

import com.expensetracker.auth.Authentication;
import com.expensetracker.db.MySQLConnection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class User implements Authentication {
    private String id;
    private String username;
    private String email;
    private String passwordHash;
    private double totalBudget;

    public User(String username, String email, String passwordHash, double totalBudget) {
        setUsername(username);
        setEmail(email);
        this.passwordHash = passwordHash;
        setTotalBudget(totalBudget);
    }

    public User(String username, String email, String password) {
        this(username, email, generatePasswordHash(password), 0.0);
    }

    private static String generatePasswordHash(String password) {
        return String.valueOf(password.hashCode()); // Insecure; replace with BCrypt in production
    }

    public String getId() { return id; }
    protected void setId(String id) { this.id = id; }

    public String getUsername() { return (username == null || username.trim().isEmpty()) ? "Unnamed User" : username; }
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty.");
        }
        this.username = username;
    }

    public String getEmail() { return (email == null || email.trim().isEmpty()) ? "No Email Provided" : email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        this.email = email;
    }

    public double getTotalBudget() { return totalBudget; }
    public void setTotalBudget(double totalBudget) {
        if (totalBudget < 0) {
            throw new IllegalArgumentException("Total budget cannot be negative.");
        }
        this.totalBudget = totalBudget;
    }

    public void save() {
        String query;
        if (getId() == null) {
            setId(generateNextUserId());
            query = "INSERT INTO Users (id, username, email, password_hash, total_budget) VALUES ('" + getId() + "', '" + getUsername() + "', '" + getEmail() + "', '" + passwordHash + "', " + getTotalBudget() + ")";
        } else {
            query = "UPDATE Users SET username = '" + getUsername() + "', email = '" + getEmail() + "', password_hash = '" + passwordHash + "', total_budget = " + getTotalBudget() + " WHERE id = '" + getId() + "'";
        }
        MySQLConnection.executeUpdate(query);
    }

    private static String generateNextUserId() {
        String query = "SELECT id FROM Users ORDER BY id DESC LIMIT 1";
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
        return "U" + String.format("%02d", max + 1);
    }

    public static void displayAllUsers() {
        System.out.println("\n=== Registered Users ===");
        String query = "SELECT * FROM Users";
        ResultSet rs = MySQLConnection.executeQuery(query);
        boolean found = false;
        try {
            while (rs != null && rs.next()) {
                System.out.println("User { ID='" + rs.getString("id") + "', Username='" + rs.getString("username") + "', Email='" + rs.getString("email") + "', TotalBudget=$" + rs.getDouble("total_budget") + " }");
                System.out.println("-------------------------");
                found = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (!found) {
            System.out.println("No users registered yet.");
        }
    }

    public static User findUserById(String userId) {
        String query = "SELECT * FROM Users WHERE id = '" + userId + "'";
        return getUserFromResultSet(query);
    }

    public static User findUserByEmail(String email) {
        String query = "SELECT * FROM Users WHERE email = '" + email + "'";
        return getUserFromResultSet(query);
    }

    private static User getUserFromResultSet(String query) {
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            if (rs != null && rs.next()) {
                String id = rs.getString("id");
                String username = rs.getString("username");
                String email = rs.getString("email");
                String pwHash = rs.getString("password_hash");
                double budget = rs.getDouble("total_budget");
                User user = new User(username, email, pwHash, budget);
                user.setId(id);
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean register(String username, String email, String password) {
        return registerUser(username, email, password); // Delegate to static method
    }

    public static boolean registerUser(String username, String email, String password) {
        if (findUserByEmail(email) != null) {
            System.out.println("Registration failed: An account with this email already exists.");
            return false;
        }
        String hash = generatePasswordHash(password);
        String id = generateNextUserId();
        String query = "INSERT INTO Users (id, username, email, password_hash, total_budget) VALUES ('" + id + "', '" + username + "', '" + email + "', '" + hash + "', 0.0)";
        int rows = MySQLConnection.executeUpdate(query);
        if (rows > 0) {
            System.out.println("User '" + username + "' registered successfully!");
            return true;
        }
        return false;
    }

    @Override
    public User login(String email, String password) {
        return loginUser(email, password); // Delegate to static method
    }

    public static User loginUser(String email, String password) {
        User user = findUserByEmail(email);
        if (user != null && user.passwordHash.equals(generatePasswordHash(password))) {
            System.out.println("Login successful for user: " + user.getUsername() + " at " + LocalDateTime.now(ZoneId.of("+07:00")));
            return user;
        } else {
            System.out.println("Login failed: Invalid email or password. Time: " + LocalDateTime.now(ZoneId.of("+07:00")));
            return null;
        }
    }

    public void updateBudgetFromExpenses() {
        String query = "SELECT SUM(amount) FROM Expense WHERE user_id = '" + getId() + "' AND expense_date <= '" + LocalDate.now() + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            if (rs != null && rs.next()) {
                double totalExpenses = rs.getDouble(1);
                setTotalBudget(Math.max(0, getTotalBudget() - totalExpenses)); // Adjust budget
                save(); // Persist the update
                System.out.println("Budget updated for " + getUsername() + " at " + LocalDateTime.now(ZoneId.of("+07:00")) + ". New budget: $" + getTotalBudget());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String toString() {
        return "User { ID='" + id + "', Username='" + username + "', Email='" + email + "', TotalBudget=$" + totalBudget + " }";
    }
}