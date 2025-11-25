package com.example.sprintproject.models;

import com.example.sprintproject.models.objects.Budget;

public class BudgetWithProgress {
    private final String id;
    private final Budget budget;
    private final double remaining;
    private double totalSpent;
    private double progressFraction;

    public BudgetWithProgress(String id, Budget budget, double totalSpent) {
        this.id = id;
        this.budget = budget;
        this.totalSpent = totalSpent;
        this.remaining = Math.max(0, budget.getTotalAmount() - totalSpent);
        progressFraction = 0.0;
    }

    public String getId() {
        return id;
    }

    public Budget getBudget() {
        return budget;
    }

    public double getTotalSpent() {
        totalSpent = (budget.getCalculatedSpentToDate() < 0)
            ? totalSpent : budget.getCalculatedSpentToDate();
        return totalSpent;
    }

    public double getRemaining() {
        return remaining;
    }

    public double getProgressFraction() {
        double spent = getTotalSpent();
        double total = budget.getTotalAmount();
        this.progressFraction = total > 0 ? Math.min(1.0, spent / total) : 0;
        return progressFraction;
    }

    public double getSurplus() {
        return budget.getTotalAmount() - totalSpent;
    }
}
