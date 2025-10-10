package com.example.sprintproject.models;

import java.util.Date;

public class Budget {
    private String title;
    private double totalAmount;
    private Category category;
    private Frequency frequency;
    private Date startDate;

    public Budget() {
    } // Needed for Firestore

    public Budget(String title, double totalAmount,
                  Category category, Frequency frequency, Date startDate) {
        this.title = title;
        this.totalAmount = totalAmount;
        this.category = category;
        this.frequency = frequency;
        this.startDate = startDate;
    }

    // Getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public enum Category {
        FOOD,
        TRANSPORTATION,
        ENTERTAINMENT,
        UTILITIES,
        OTHER
    }

    public enum Frequency {
        WEEKLY,
        MONTHLY
    }
}

