package com.expensetracker.gui;

import com.expensetracker.db.MySQLConnection;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.RecurringExpense;
import com.expensetracker.model.User;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainDashboardGUI extends JFrame {
    private User loggedInUser;
    private JLabel welcomeLabel;
    private JButton addCategoryButton;
    private JButton displayCategoriesButton;
    private JButton addExpenseButton;
    private JButton displayExpensesButton;
    private JButton addRecurringExpenseButton;
    private JButton displayRecurringExpensesButton;
    private JButton viewBudgetButton;
    private JButton logoutButton;

    public MainDashboardGUI(User user) {
        this.loggedInUser = user;
        setTitle("Expense Tracker Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeComponents();
        setupLayout();
        addEventListeners();

        setVisible(true);
    }

    private void initializeComponents() {
        welcomeLabel = new JLabel("Welcome, " + loggedInUser.getUsername() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        addCategoryButton = new JButton("Add Category");
        displayCategoriesButton = new JButton("Display My Categories");
        addExpenseButton = new JButton("Add Expense");
        displayExpensesButton = new JButton("Display My Expenses");
        addRecurringExpenseButton = new JButton("Add Recurring Expense");
        displayRecurringExpensesButton = new JButton("Display My Recurring Expenses");
        viewBudgetButton = new JButton("View My Total Budget and Expenses");
        logoutButton = new JButton("Logout");

        // Style buttons
        JButton[] buttons = {addCategoryButton, displayCategoriesButton, addExpenseButton, displayExpensesButton,
                addRecurringExpenseButton, displayRecurringExpensesButton, viewBudgetButton, logoutButton};
        for (JButton button : buttons) {
            button.setBackground(new Color(255, 102, 51));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
        }
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        mainPanel.add(welcomeLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        Dimension buttonSize = new Dimension(300, 35);
        addCategoryButton.setMaximumSize(buttonSize);
        displayCategoriesButton.setMaximumSize(buttonSize);
        addExpenseButton.setMaximumSize(buttonSize);
        displayExpensesButton.setMaximumSize(buttonSize);
        addRecurringExpenseButton.setMaximumSize(buttonSize);
        displayRecurringExpensesButton.setMaximumSize(buttonSize);
        viewBudgetButton.setMaximumSize(buttonSize);
        logoutButton.setMaximumSize(buttonSize);

        mainPanel.add(addCategoryButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(displayCategoriesButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(addExpenseButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(displayExpensesButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(addRecurringExpenseButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(displayRecurringExpensesButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(viewBudgetButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(logoutButton);

        add(mainPanel);
    }

    private void addEventListeners() {
        addCategoryButton.addActionListener(e -> handleAddCategory());
        displayCategoriesButton.addActionListener(e -> handleDisplayCategories());
        addExpenseButton.addActionListener(e -> handleAddExpense());
        displayExpensesButton.addActionListener(e -> handleDisplayExpenses());
        addRecurringExpenseButton.addActionListener(e -> handleAddRecurringExpense());
        displayRecurringExpensesButton.addActionListener(e -> handleDisplayRecurringExpenses());
        viewBudgetButton.addActionListener(e -> handleViewBudget());
        logoutButton.addActionListener(e -> handleLogout());
    }

    private void handleAddCategory() {
        JTextField nameField = new JTextField();
        JTextField limitField = new JTextField();
        Object[] message = {
                "Category Name:", nameField,
                "Limit Amount (0 for no limit, max 500):", limitField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Category", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            double limitAmount;
            try {
                limitAmount = Double.parseDouble(limitField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid limit amount.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Category newCategory = new Category(name, limitAmount, loggedInUser.getId());
            newCategory.save();
            JOptionPane.showMessageDialog(this, "Category '" + name + "' added successfully!");
        }
    }

    private void handleDisplayCategories() {
        StringBuilder sb = new StringBuilder();
        String query = "SELECT * FROM Category WHERE user_id = '" + loggedInUser.getId() + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            boolean found = false;
            while (rs != null && rs.next()) {
                sb.append("Category ID: ").append(rs.getString("id")).append("\n");
                sb.append("Name: ").append(rs.getString("category_name")).append("\n");
                sb.append("Limit Amount: $").append(rs.getDouble("limit_amount")).append("\n");
                sb.append("Total Expense: $").append(rs.getDouble("total_expense")).append("\n");
                sb.append("Remainder: $").append(rs.getDouble("remainder")).append("\n");
                java.sql.Date sqlDate = rs.getDate("last_expense_date");
                sb.append("Last Expense Date: ").append(sqlDate != null ? sqlDate.toLocalDate() : "N/A").append("\n");
                sb.append("-------------------------\n");
                found = true;
            }
            if (!found) {
                sb.append("No categories found for this user.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sb.append("Error fetching categories.");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "My Categories", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleAddExpense() {
        JTextField amountField = new JTextField();
        JTextField categoryIdField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField noteField = new JTextField();
        Object[] message = {
                "Expense Amount:", amountField,
                "Category ID (e.g., C0000001):", categoryIdField,
                "Expense Date (YYYY-MM-DD):", dateField,
                "Note (optional):", noteField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Expense", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            double amount;
            try {
                amount = Double.parseDouble(amountField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String categoryId = categoryIdField.getText();
            Category category = Category.findCategoryById(categoryId, loggedInUser.getId());
            if (category == null) {
                JOptionPane.showMessageDialog(this, "Invalid Category ID or category does not belong to you.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            LocalDate expenseDate;
            try {
                expenseDate = LocalDate.parse(dateField.getText(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Using today's date.", "Warning", JOptionPane.WARNING_MESSAGE);
                expenseDate = LocalDate.now();
            }
            String note = noteField.getText();
            Expense newExpense = new Expense(expenseDate, amount, loggedInUser.getId(), categoryId, note);
            newExpense.save();
            category.addExpense(amount);
            JOptionPane.showMessageDialog(this, "Expense added successfully!");
        }
    }

    private void handleDisplayExpenses() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Date", "Amount", "Category ID", "Note"}, 0);
        String query = "SELECT * FROM Expense WHERE user_id = '" + loggedInUser.getId() + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        double total = 0.0;
        try {
            while (rs != null && rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("id"),
                        rs.getDate("expense_date").toLocalDate(),
                        rs.getDouble("amount"),
                        rs.getString("category_id"),
                        rs.getString("note")
                });
                total += rs.getDouble("amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        JPanel panel = new JPanel();
        panel.add(scrollPane);
        panel.add(new JLabel("Total Expenses: $" + total));
        JOptionPane.showMessageDialog(this, panel, "My Expenses", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleAddRecurringExpense() {
        JTextField amountField = new JTextField();
        JTextField frequencyField = new JTextField();
        JTextField startDateField = new JTextField();
        JTextField endDateField = new JTextField();
        JTextField categoryIdField = new JTextField();
        Object[] message = {
                "Amount:", amountField,
                "Frequency (daily, weekly, monthly, yearly):", frequencyField,
                "Start Date (YYYY-MM-DD):", startDateField,
                "End Date (YYYY-MM-DD, optional):", endDateField,
                "Category ID:", categoryIdField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Recurring Expense", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            double amount;
            try {
                amount = Double.parseDouble(amountField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String frequency = frequencyField.getText();
            LocalDate startDate;
            try {
                startDate = LocalDate.parse(startDateField.getText(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid start date. Using today's date.", "Warning", JOptionPane.WARNING_MESSAGE);
                startDate = LocalDate.now();
            }
            LocalDate endDate = null;
            String endDateStr = endDateField.getText();
            if (!endDateStr.isEmpty()) {
                try {
                    endDate = LocalDate.parse(endDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                } catch (DateTimeParseException e) {
                    JOptionPane.showMessageDialog(this, "Invalid end date. Setting to null.", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
            String categoryId = categoryIdField.getText();
            Category category = Category.findCategoryById(categoryId, loggedInUser.getId());
            if (category == null) {
                JOptionPane.showMessageDialog(this, "Invalid Category ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            RecurringExpense newRecurring = new RecurringExpense(amount, frequency, startDate, endDate, loggedInUser.getId(), categoryId);
            newRecurring.save();
            JOptionPane.showMessageDialog(this, "Recurring Expense added successfully!");
        }
    }

    private void handleDisplayRecurringExpenses() {
        StringBuilder sb = new StringBuilder();
        String query = "SELECT * FROM RecurringExpense WHERE user_id = '" + loggedInUser.getId() + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            boolean found = false;
            while (rs != null && rs.next()) {
                sb.append("ID: ").append(rs.getString("id")).append("\n");
                sb.append("Amount: $").append(rs.getDouble("amount")).append("\n");
                sb.append("Frequency: ").append(rs.getString("frequency")).append("\n");
                sb.append("Start Date: ").append(rs.getDate("start_date").toLocalDate()).append("\n");
                java.sql.Date sqlEndDate = rs.getDate("end_date");
                sb.append("End Date: ").append(sqlEndDate != null ? sqlEndDate.toLocalDate() : "Ongoing").append("\n");
                sb.append("Category ID: ").append(rs.getString("category_id")).append("\n");
                sb.append("-------------------------\n");
                found = true;
            }
            if (!found) {
                sb.append("No recurring expenses found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sb.append("Error fetching recurring expenses.");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "My Recurring Expenses", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleViewBudget() {
        double totalExpenses = 0.0;
        String query = "SELECT SUM(amount) FROM Expense WHERE user_id = '" + loggedInUser.getId() + "'";
        ResultSet rs = MySQLConnection.executeQuery(query);
        try {
            if (rs != null && rs.next()) {
                totalExpenses = rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        String summary = "Total Budget: $" + loggedInUser.getTotalBudget() + "\n" +
                "Total Expenses: $" + totalExpenses + "\n" +
                "Remaining Budget: $" + (loggedInUser.getTotalBudget() - totalExpenses);
        JOptionPane.showMessageDialog(this, summary, "Financial Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleLogout() {
        JOptionPane.showMessageDialog(this, "Logged out successfully.");
        dispose();
        new SignInGUI(); // Return to sign-in
    }
}
