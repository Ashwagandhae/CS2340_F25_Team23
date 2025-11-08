package com.example.sprintproject.models;

public class GroupProgress {
    private Group group;
    // sum of expense amounts attributed to this group
    private double expenseSum;
    private double progressFraction;

    public GroupProgress(Group group, double expenseSum, double progressFraction) {
        this.group = group;
        this.expenseSum = expenseSum;
        this.progressFraction = progressFraction;
    }

    public Group getGroup() {
        return group;
    }

    public double getExpenseSum() {
        return expenseSum;
    }

    public double getProgressFraction() {
        return progressFraction;
    }

    public String getId() {
        return group != null ? group.getId() : null;
    }
}
