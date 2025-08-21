package com.expensetracker.gui;

import com.expensetracker.model.User;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

class EmailFocusHandler implements FocusListener {
    private final JTextField field;

    public EmailFocusHandler(JTextField field) {
        this.field = field;
    }

    public void focusGained(FocusEvent e) {
        if (field.getText().equals("Email")) {
            field.setText("");
            field.setForeground(Color.BLACK);
        }
    }

    public void focusLost(FocusEvent e) {
        if (field.getText().isEmpty()) {
            field.setText("Email");
            field.setForeground(Color.GRAY);
        }
    }
}

class PasswordFocusHandler implements FocusListener {
    private final JPasswordField field;

    public PasswordFocusHandler(JPasswordField field) {
        this.field = field;
    }

    public void focusGained(FocusEvent e) {
        if (String.valueOf(field.getPassword()).equals("Password")) {
            field.setText("");
            field.setEchoChar('•');
            field.setForeground(Color.BLACK);
        }
    }

    public void focusLost(FocusEvent e) {
        if (String.valueOf(field.getPassword()).isEmpty()) {
            field.setText("Password");
            field.setEchoChar((char) 0);
            field.setForeground(Color.GRAY);
        }
    }
}

public class SignInGUI extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JCheckBox rememberMeCheckBox;
    private JButton signInButton;
    private JButton updateBudgetButton; // New button for budget update
    private JLabel forgotPasswordLabel;
    private JLabel createAccountLabel;
    private User loggedInUser; // Track the current logged-in user

    public SignInGUI() {
        loggedInUser = null; // Initialize
        setTitle("Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 450); // Increased height to accommodate new button
        setLocationRelativeTo(null);
        setResizable(false);

        initializeComponents();
        setupLayout();
        addEventListeners();

        setVisible(true);
    }

    private void initializeComponents() {
        emailField = new JTextField("Email");
        emailField.setForeground(Color.GRAY);

        passwordField = new JPasswordField("Password");
        passwordField.setEchoChar((char) 0);
        passwordField.setForeground(Color.GRAY);

        rememberMeCheckBox = new JCheckBox("Remember me");
        rememberMeCheckBox.setFont(new Font("Arial", Font.PLAIN, 12));
        rememberMeCheckBox.setBackground(Color.WHITE);

        signInButton = new JButton("SIGN IN");
        signInButton.setBackground(new Color(255, 102, 51));
        signInButton.setForeground(Color.WHITE);
        signInButton.setFont(new Font("Arial", Font.BOLD, 14));
        signInButton.setFocusPainted(false);
        signInButton.setBorderPainted(false);

        updateBudgetButton = new JButton("Update Budget");
        updateBudgetButton.setBackground(new Color(0, 128, 0)); // Green color
        updateBudgetButton.setForeground(Color.WHITE);
        updateBudgetButton.setFont(new Font("Arial", Font.BOLD, 14));
        updateBudgetButton.setFocusPainted(false);
        updateBudgetButton.setBorderPainted(false);

        forgotPasswordLabel = new JLabel("Forgot password?");
        forgotPasswordLabel.setForeground(Color.BLUE);
        forgotPasswordLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordLabel.setHorizontalAlignment(SwingConstants.CENTER);

        createAccountLabel = new JLabel("CREATE AN ACCOUNT");
        createAccountLabel.setForeground(Color.BLUE);
        createAccountLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAccountLabel.setHorizontalAlignment(SwingConstants.CENTER);
        createAccountLabel.setFont(new Font("Arial", Font.BOLD, 12));
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Sign In");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        Dimension fieldSize = new Dimension(240, 35);

        emailField.setMaximumSize(fieldSize);
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        passwordField.setMaximumSize(fieldSize);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        signInButton.setMaximumSize(fieldSize);
        signInButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInButton.setPreferredSize(fieldSize);

        updateBudgetButton.setMaximumSize(fieldSize);
        updateBudgetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateBudgetButton.setPreferredSize(fieldSize);

        forgotPasswordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        createAccountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(emailField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(passwordField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(rememberMeCheckBox);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(signInButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(updateBudgetButton); // Add the new button
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(forgotPasswordLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(createAccountLabel);

        add(mainPanel);
    }

    private void addEventListeners() {
        signInButton.addActionListener(e -> handleSignIn());

        updateBudgetButton.addActionListener(e -> {
            if (loggedInUser != null) {
                loggedInUser.updateBudgetFromExpenses();
                JOptionPane.showMessageDialog(this, "Budget updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please log in first.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        emailField.addFocusListener(new EmailFocusHandler(emailField));
        passwordField.addFocusListener(new PasswordFocusHandler(passwordField));

        forgotPasswordLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                JOptionPane.showMessageDialog(SignInGUI.this,
                        "Forgot password functionality would be implemented here.",
                        "Forgot Password", JOptionPane.INFORMATION_MESSAGE);
            }
            public void mouseEntered(MouseEvent evt) {
                forgotPasswordLabel.setForeground(new Color(0, 0, 150));
            }
            public void mouseExited(MouseEvent evt) {
                forgotPasswordLabel.setForeground(Color.BLUE);
            }
        });

        createAccountLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                new SignUpGUI();
                dispose();
            }
            public void mouseEntered(MouseEvent evt) {
                createAccountLabel.setForeground(new Color(0, 0, 150));
            }
            public void mouseExited(MouseEvent evt) {
                createAccountLabel.setForeground(Color.BLUE);
            }
        });
    }

    private void handleSignIn() {
        String email = emailField.getText();
        String password = String.valueOf(passwordField.getPassword());

        if (email.equals("Email") || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your email address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (password.equals("Password") || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User loggedInUser = User.loginUser(email, password);
        if (loggedInUser != null) {
            JOptionPane.showMessageDialog(this, "Sign in successful!");
            this.loggedInUser = loggedInUser;
            loggedInUser.updateBudgetFromExpenses();
            dispose();
            new MainDashboardGUI(loggedInUser); // Open dashboard GUI
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}