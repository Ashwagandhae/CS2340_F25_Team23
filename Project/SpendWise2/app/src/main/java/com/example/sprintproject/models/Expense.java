package com.example.sprintproject.models;

import com.example.sprintproject.objects.Budget;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Expense {
    @Exclude
    private String id; // docId Firestore

    private String name;
    private Double amount;
    private Budget.Category category; // Enum: FOOD, TRANSPORTATION, ...
    private String note;
    private Date date;
    private String budgetRef;
    private String groupRef;

    @ServerTimestamp
    private Date createdAt;

    public Expense() {
    }

    public Expense(String name, Double amount, Budget.Category category,
            String note, Date date, String budgetRef) {
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.budgetRef = budgetRef;
    }

    // optional group reference (group id) linking this expense to a Savings Circle
    public String getGroupRef() {
        return groupRef;
    }

    public void setGroupRef(String groupRef) {
        this.groupRef = groupRef;
    }

    // getters/setters
    @Exclude
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Budget.Category getCategory() {
        return category;
    }

    public void setCategory(Budget.Category category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getBudgetRef() {
        return budgetRef;
    }

    public void setBudgetRef(String budgetRef) {
        this.budgetRef = budgetRef;
    }
}
