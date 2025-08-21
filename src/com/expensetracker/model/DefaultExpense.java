package com.expensetracker.model;

import java.time.LocalDate;

public abstract class DefaultExpense {
    private String id;
    private String categoryId;
    private String userId;
    private double amount;
    private String note;
    private LocalDate expenseDate;

    public DefaultExpense(String id, String categoryId, String userId, double amount, String note, LocalDate expenseDate) {
        setId(id);
        setCategoryId(categoryId);
        setUserId(userId);
        setAmount(amount);
        setNote(note);
        setExpenseDate(expenseDate);
    }

    protected void setId(String id) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("ID cannot be null");
        this.id = id;
    }

    protected void setCategoryId(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) throw new IllegalArgumentException("Category ID cannot be null");
        this.categoryId = categoryId;
    }

    protected void setUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) throw new IllegalArgumentException("User ID cannot be null");
        this.userId = userId;
    }

    protected void setAmount(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        this.amount = amount;
    }

    protected void setNote(String note) { this.note = (note == null) ? "" : note; }

    protected void setExpenseDate(LocalDate expenseDate) {
        if (expenseDate == null) throw new IllegalArgumentException("Date cannot be null");
        this.expenseDate = expenseDate;
    }

    public String getId() { return id; }
    public String getCategoryId() { return categoryId; }
    public String getUserId() { return userId; }
    public double getAmount() { return amount; }
    public String getNote() { return note; }
    public LocalDate getExpenseDate() { return expenseDate; }

    public abstract void printSummary();

    @Override
    public String toString() {
        return "DefaultExpense [ID=" + id + ", CategoryId=" + categoryId + ", UserId=" + userId +
               ", Amount=" + amount + ", Note=" + note + ", Date=" + expenseDate + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DefaultExpense other = (DefaultExpense) obj;
        return Double.compare(amount, other.amount) == 0 &&
               id.equals(other.id) &&
               categoryId.equals(other.categoryId) &&
               userId.equals(other.userId) &&
               note.equals(other.note) &&
               expenseDate.equals(other.expenseDate);
    }
}