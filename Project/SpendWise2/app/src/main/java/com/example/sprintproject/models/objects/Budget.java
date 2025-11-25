package com.example.sprintproject.models.objects;

import java.util.Date;

public class Budget {
    private String title;
    private double totalAmount;
    private Category category;
    private Frequency frequency;
    private Date startDate;
    private Date createdAt;

    private double calculatedSpentToDate;
    private double remaining;
    private transient String firestoreId;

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
        this.calculatedSpentToDate = -1.0;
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

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public double getCalculatedSpentToDate() {
        return calculatedSpentToDate;
    }

    public void setCalculatedSpentToDate(double spentToDate) {
        this.calculatedSpentToDate = spentToDate;
    }

    public double getRemaining() {
        return remaining;
    }

    public void setRemaining(double remaining) {
        this.remaining = remaining;
    }

    public String getFirestoreId() {
        return firestoreId;
    }

    public void setFirestoreId(String firestoreId) {
        this.firestoreId = firestoreId;
    }

    private double calcRemaining(double totalAmount, double spentToDate) {
        return totalAmount - spentToDate;
    }

    private double calcSpentToDate(double totalAmount, double remaining) {
        return totalAmount - remaining;
    }

    private double calcTotalAmount(double spentToDate, double remaining) {
        return spentToDate + remaining;
    }

    public void addExpense(double amount) {
        this.calculatedSpentToDate += amount;
        this.remaining = calcRemaining(this.totalAmount, this.calculatedSpentToDate);
    }

    public boolean isActive() {
        Date selected = AppDateManager.getInstance().getSelectedDate();
        long millisBetween = selected.getTime() - this.startDate.getTime();

        if (this.frequency == Frequency.WEEKLY) {
            return millisBetween < 7L * 24 * 60 * 60 * 1000;
        } else if (this.frequency == Frequency.MONTHLY) {
            return millisBetween < 30L * 24 * 60 * 60 * 1000;
        }

        return false;
    }


    public void twoOfThree(double totalAmount, double spentToDate, double remaining) {
        if (totalAmount < 0 && !(spentToDate < 0 || remaining < 0)) {
            this.setCalculatedSpentToDate(spentToDate);
            this.setRemaining(remaining);
            this.setTotalAmount(calcTotalAmount(spentToDate, remaining));
        } else if (spentToDate < 0 && !(totalAmount < 0 || remaining < 0)) {
            this.setTotalAmount(totalAmount);
            this.setRemaining(remaining);
            this.setCalculatedSpentToDate(calcSpentToDate(totalAmount, remaining));
        } else if (remaining < 0 && !(totalAmount < 0 || spentToDate < 0)) {
            this.setTotalAmount(totalAmount);
            this.setCalculatedSpentToDate(spentToDate);
            this.setRemaining(calcRemaining(totalAmount, spentToDate));
        }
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

        public static Category fromString(String input) {
            for (Category c : Category.values()) {
                if (c.label.equalsIgnoreCase(input)) {
                    return c;
                }
            }
            return OTHER;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public enum Frequency {
        WEEKLY("Weekly"),
        MONTHLY("Monthly");

        private final String label;

        Frequency(String label) {
            this.label = label;
        }

        public static Frequency fromString(String input) {
            for (Frequency f : Frequency.values()) {
                if (f.label.equalsIgnoreCase(input)) {
                    return f;
                }
            }
            return MONTHLY;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}