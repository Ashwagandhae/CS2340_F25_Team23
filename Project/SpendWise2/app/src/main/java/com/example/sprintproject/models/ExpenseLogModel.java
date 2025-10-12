package com.example.sprintproject.models;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class ExpenseLogModel {
    @Exclude
    private String id;        // không lưu vào Firestore

    private String title;
    private Double amount;    // dùng Double (nullable) cho an toàn mapping
    private String category;
    private Date date;

    @ServerTimestamp
    private Date createdAt;

    // Bắt buộc: ctor rỗng
    public ExpenseLogModel() {}

    // Tiện: ctor đầy đủ (không bắt buộc)
    public ExpenseLogModel(String title, Double amount, String category, Date date) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // Dùng trong seedIfEmpty()
    public static ExpenseLogModel sample(String title, double amount, String category, Date when) {
        return new ExpenseLogModel(title, amount, category, when);
    }

    // Getters/Setters
    @Exclude public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
