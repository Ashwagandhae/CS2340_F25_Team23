package com.example.sprintproject.objects;

import java.util.Date;

public class Budget {
    private String title;
    private double totalAmount;
    private Category category;
    private Frequency frequency;
    private String startDate;

    public Budget() {
    } // Needed for Firestore

    public Budget(String title, double totalAmount,
                  String categoryStr, String frequencyStr, String startDate) {
        this.title = title;
        this.totalAmount = totalAmount;
        this.category = Category.fromString(categoryStr);
        this.frequency = Frequency.fromString(frequencyStr);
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

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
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