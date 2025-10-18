package com.example.sprintproject.objects;

import java.util.Date;

public class Budget {
    private String title;
    private double totalAmount;
    private Category category;
    private Frequency frequency;
    private Date startDate;
    private Date createdAt;

    private double spentToDate;
    private double remaining;

    public Budget() {
    }

    public Budget(String title, double totalAmount,
                  String categoryStr, String frequencyStr, Date startDate) {
        this.title = title;
        this.totalAmount = totalAmount;
        this.category = Category.fromString(categoryStr);
        this.frequency = Frequency.fromString(frequencyStr);
        this.startDate = startDate;
        this.createdAt = new Date();
    }


    // Getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getTotalAmount() {
        return spentToDate + remaining;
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

    public Date getCreatedAt() {
        return createdAt;
    }

    private double getRemaining() {
        return totalAmount - spentToDate;
    }

    private double getSpentToDate() {
        return totalAmount - remaining;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }


    public enum Category {
        FOOD("Food"),
        TRANSPORTATION("Transportation"),
        ENTERTAINMENT("Entertainment"),
        UTILITIES("Utilities"),
        OTHER("Other");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }

        public static Category fromString(String input) {
            for (Category c : Category.values()) {
                if (c.label.equalsIgnoreCase(input)) {
                    return c;
                }
            }
            return OTHER;
        }
    }

    public enum Frequency {
        WEEKLY("Weekly"),
        MONTHLY("Monthly");

        private final String label;

        Frequency(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }

        public static Frequency fromString(String input) {
            for (Frequency f : Frequency.values()) {
                if (f.label.equalsIgnoreCase(input)) {
                    return f;
                }
            }
            return MONTHLY;
        }
    }
}