package com.expensetracker.app;

import com.expensetracker.db.MySQLConnection;
import com.expensetracker.gui.SignInGUI;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.RecurringExpense;
import com.expensetracker.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import javax.swing.*;

public class ExpenseTrackerApp {
    private static User loggedInUser = null;

    public static void main(String[] args) {
        MySQLConnection.getConnection();
        // Start with GUI for authenticationñ
        SwingUtilities.invokeLater(SignInGUI::new);
        // Close connection on JVM exit
        Runtime.getRuntime().addShutdownHook(new Thread(MySQLConnection::closeConnection));
    }

    public static void runConsoleApp(User user) {
        loggedInUser = user;
        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            displayMainMenu();
            choice = sc.nextInt();
            sc.nextLine();
            handleLoggedInUserChoice(choice, sc);
        } while (choice != 8);
        sc.close();
        loggedInUser = null;
        // Re-open sign-in after logout
        SwingUtilities.invokeLater(SignInGUI::new);
    }

    private static void displayMainMenu() {
        System.out.println("\nWelcome, " + loggedInUser.getUsername() + "!");
        System.out.println("1. Add Category");
        System.out.println("2. Display My Categories");
        System.out.println("3. Add Expense");
        System.out.println("4. Display My Expenses");
        System.out.println("5. Add Recurring Expense");
        System.out.println("6. Display My Recurring Expenses");
        System.out.println("7. View My Total Budget and Expenses");
        System.out.println("8. Logout");
        System.out.print("Enter your choice: ");
    }

    private static void handleLoggedInUserChoice(int choice, Scanner sc) {
        switch (choice) {
            case 1:
                Category.addCategory(sc, loggedInUser.getId());
                break;
            case 2:
                Category.displayUserCategories(loggedInUser.getId());
                break;
            case 3:
                Expense.addExpense(sc, loggedInUser.getId());
                break;
            case 4:
                Expense.displayUserExpenses(loggedInUser.getId());
                break;
            case 5:
                RecurringExpense.addRecurringExpense(sc, loggedInUser.getId());
                break;
            case 6:
                RecurringExpense.displayUserRecurringExpenses(loggedInUser.getId());
                break;
            case 7:
                System.out.println("\n=== Your Financial Summary ===");
                System.out.println("Total Budget: $" + loggedInUser.getTotalBudget());
                double currentUserExpenses = 0.0;
                String query = "SELECT SUM(amount) FROM Expenses WHERE user_id = '" + loggedInUser.getId() + "'";
                ResultSet rs = MySQLConnection.executeQuery(query);
                try {
                    if (rs != null && rs.next()) {
                        currentUserExpenses = rs.getDouble(1);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                System.out.println("Total Expenses: $" + currentUserExpenses);
                System.out.println("Remaining Budget: $" + (loggedInUser.getTotalBudget() - currentUserExpenses));
                break;
            case 8:
                loggedInUser = null;
                System.out.println("Logged out successfully.");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
}