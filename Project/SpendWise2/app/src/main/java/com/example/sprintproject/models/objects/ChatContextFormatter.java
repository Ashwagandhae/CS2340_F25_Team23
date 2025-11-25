package com.example.sprintproject.models.objects;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Converts Budget & Expense objects into a compact, LLM-friendly text block.
 * Uses AppDateManager.getSelectedDate() for relative date calculations.
 */
public class ChatContextFormatter {
    private static final SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("MMM dd, yyyy");

    public static String formatBudgets(List<Budget> budgets) {
        if (budgets == null || budgets.isEmpty()) {
            return "No budgets found.\n";
        }

        StringBuilder sb = new StringBuilder("User Budgets:\n");
        for (Budget b : budgets) {
            sb.append("- ").append(b.getTitle())
                .append(" | Category: ").append(b.getCategory())
                .append(" | Frequency: ").append(b.getFrequency())
                .append(" | Total: $").append(round(b.getTotalAmount()))
                .append(" | Spent: $").append(round(b.getCalculatedSpentToDate()))
                .append(" | Remaining: $").append(round(b.getRemaining()))
                .append(" | Start: ").append(formatOrRelative(b.getStartDate()))
                .append(" | Active: ").append(b.isActive() ? "Yes" : "No")
                .append("\n");
        }
        return sb.toString();
    }

    public static String formatExpenses(List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) {
            return "No recent expenses found.\n";
        }

        StringBuilder sb = new StringBuilder("Recent Expenses:\n");
        for (Expense e : expenses) {
            sb.append("- ").append(e.getName() == null ? "Unnamed" : e.getName())
                .append(" | $").append(round(e.getAmount()))
                .append(" | Category: ").append(e.getCategory())
                .append(" | Date: ").append(formatOrRelative(e.getDate()))
                .append(" | Note: ").append(e.getNote() == null ? "None" : e.getNote())
                .append("\n");
        }
        return sb.toString();
    }

    private static String formatOrRelative(Date date) {
        if (date == null) {
            return "unknown date";
        }
        Date selected = AppDateManager.getInstance().getSelectedDate();
        long diffMillis = date.getTime() - selected.getTime();
        long days = diffMillis / (24L * 60 * 60 * 1000);

        if (days == 0) {
            return "today (" + SIMPLE_DATE_FORMAT.format(date) + ")";
        }
        if (days == 1) {
            return "tomorrow (" + SIMPLE_DATE_FORMAT.format(date) + ")";
        }
        if (days == -1) {
            return "yesterday (" + SIMPLE_DATE_FORMAT.format(date) + ")";
        }
        if (days > 1) {
            return "in " + days + " days (" + SIMPLE_DATE_FORMAT.format(date) + ")";
        }
        return Math.abs(days) + " days ago (" + SIMPLE_DATE_FORMAT.format(date) + ")";
    }

    private static String round(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            return "0.0";
        }
        return String.format("%.2f", v);
    }
}
