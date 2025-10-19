package com.example.sprintproject.models;

import com.example.sprintproject.objects.Budget;

public class BudgetWithProgress {
    private final String id;
    private final Budget budget;
    private final double totalSpent;
    private final double remaining;
    private final double progressFraction;

    public BudgetWithProgress(String id, Budget budget, double totalSpent) {
        this.id = id;
        this.budget = budget;
        this.totalSpent = totalSpent;
        this.remaining = Math.max(0, budget.getTotalAmount() - totalSpent);
        this.progressFraction = Math.min(1.0, totalSpent / budget.getTotalAmount());
    }

    public String getId() {
        return id;
    }

    public Budget getBudget() {
        return budget;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public double getRemaining() {
        return remaining;
    }

    public double getProgressFraction() {
        return progressFraction;
    }

    public double getSurplus() {
        return budget.getTotalAmount() - totalSpent;
    }
}
