package com.expensetracker.gui;

import com.expensetracker.model.User;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

class SignUpUsernameFocusHandler implements FocusListener {
    private final JTextField field;

    public SignUpUsernameFocusHandler(JTextField field) { this.field = field; }

    public void focusGained(FocusEvent e) {
        if (field.getText().equals("Username")) {
            field.setText("");
            field.setForeground(Color.BLACK);
        }
    }
    public void focusLost(FocusEvent e) {
        if (field.getText().isEmpty()) {
            field.setText("Username");
            field.setForeground(Color.GRAY);
        }
    }
}

class SignUpEmailFocusHandler implements FocusListener {
    private final JTextField field;

    public SignUpEmailFocusHandler(JTextField field) { this.field = field; }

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

class SignUpPasswordFocusHandler implements FocusListener {
    private final JPasswordField field;
    private final String placeholder;

    public SignUpPasswordFocusHandler(JPasswordField field, String placeholder) {
        this.field = field;
        this.placeholder = placeholder;
    }

    public void focusGained(FocusEvent e) {
        if (String.valueOf(field.getPassword()).equals(placeholder)) {
            field.setText("");
            field.setEchoChar('•');
            field.setForeground(Color.BLACK);
        }
    }
    public void focusLost(FocusEvent e) {
        if (String.valueOf(field.getPassword()).isEmpty()) {
            field.setText(placeholder);
            field.setEchoChar((char) 0);
            field.setForeground(Color.GRAY);
        }
    }
}

public class SignUpGUI extends JFrame {
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton signUpButton;
    private JLabel backToSignInLabel;

    public SignUpGUI() {
        setTitle("Sign Up");
        setSize(300, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        usernameField = new JTextField("Username");
        usernameField.setForeground(Color.GRAY);
        emailField = new JTextField("Email");
        emailField.setForeground(Color.GRAY);
        passwordField = new JPasswordField("Password");
        passwordField.setEchoChar((char)0); passwordField.setForeground(Color.GRAY);
        confirmPasswordField = new JPasswordField("Confirm Password");
        confirmPasswordField.setEchoChar((char)0); confirmPasswordField.setForeground(Color.GRAY);

        signUpButton = new JButton("SIGN UP");
        signUpButton.setBackground(new Color(255,102,51));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setFont(new Font("Arial", Font.BOLD, 14));
        signUpButton.setFocusPainted(false);
        signUpButton.setBorderPainted(false);

        backToSignInLabel = new JLabel("Back to Sign In");
        backToSignInLabel.setForeground(Color.BLUE);
        backToSignInLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backToSignInLabel.setHorizontalAlignment(SwingConstants.CENTER);
        backToSignInLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Sign Up");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));

        Dimension fieldSize = new Dimension(240,35);
        usernameField.setMaximumSize(fieldSize); usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setMaximumSize(fieldSize); emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(fieldSize); passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        confirmPasswordField.setMaximumSize(fieldSize); confirmPasswordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        signUpButton.setMaximumSize(fieldSize); signUpButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backToSignInLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(usernameField);
        mainPanel.add(Box.createRigidArea(new Dimension(0,15)));
        mainPanel.add(emailField);
        mainPanel.add(Box.createRigidArea(new Dimension(0,15)));
        mainPanel.add(passwordField);
        mainPanel.add(Box.createRigidArea(new Dimension(0,15)));
        mainPanel.add(confirmPasswordField);
        mainPanel.add(Box.createRigidArea(new Dimension(0,20)));
        mainPanel.add(signUpButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0,30)));
        mainPanel.add(backToSignInLabel);

        add(mainPanel);

        // Add focus listeners
        usernameField.addFocusListener(new SignUpUsernameFocusHandler(usernameField));
        emailField.addFocusListener(new SignUpEmailFocusHandler(emailField));
        passwordField.addFocusListener(new SignUpPasswordFocusHandler(passwordField,"Password"));
        confirmPasswordField.addFocusListener(new SignUpPasswordFocusHandler(confirmPasswordField,"Confirm Password"));

        // Add button action
        signUpButton.addActionListener(e -> handleSignUp());

        backToSignInLabel.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){ dispose(); new SignInGUI(); }
            public void mouseEntered(MouseEvent e){ backToSignInLabel.setForeground(new Color(0,0,150)); }
            public void mouseExited(MouseEvent e){ backToSignInLabel.setForeground(Color.BLUE); }
        });

        setVisible(true);
    }

    private void handleSignUp(){
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = String.valueOf(passwordField.getPassword());
        String confirm = String.valueOf(confirmPasswordField.getPassword());

        if (username.equals("Username") || username.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please enter your username.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(email.equals("Email") || email.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please enter your email.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(password.equals("Password") || password.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please enter your password.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(!password.equals(confirm)){
            JOptionPane.showMessageDialog(this,"Passwords do not match.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (User.registerUser(username, email, password)){
            JOptionPane.showMessageDialog(this,"Sign up successful! Please sign in.","Sign Up",JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new SignInGUI();
        } else {
            JOptionPane.showMessageDialog(this,"Sign up failed.","Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}