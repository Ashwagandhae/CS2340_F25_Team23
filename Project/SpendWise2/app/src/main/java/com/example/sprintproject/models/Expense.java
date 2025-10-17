package com.example.sprintproject.models;


import com.example.sprintproject.objects.Budget;

import java.util.Date;

public class Expense {

    private String name;
    private double amount;
    private Budget.Category category;
    private String note;
    private Date date;
    private String budgetRef;

    public Expense() {
    }

    public Expense(String name, double amount, Budget.Category category,
                   String note, Date date, String budgetRef) {
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.budgetRef = budgetRef;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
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
