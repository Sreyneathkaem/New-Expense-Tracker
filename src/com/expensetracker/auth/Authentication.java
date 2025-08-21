package com.expensetracker.auth;

import com.expensetracker.model.User;
public interface Authentication {
    boolean register(String username, String email, String password);
    User login(String email, String password);
}