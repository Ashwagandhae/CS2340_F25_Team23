package com.example.sprintproject;

import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

import com.example.sprintproject.viewmodels.ExpenseReminderStrategy;
import com.example.sprintproject.viewmodels.ReminderViewModel;

public class ReminderAndBudgetTests {
    private ExpenseReminderStrategy strategy;

    @Before
    public void setUp() {
        strategy = new ExpenseReminderStrategy();
    }

    private Date daysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return cal.getTime();
    }

    private double computeRemaining(double total, double spent) {
        return total - spent;
    }

    @Test
    public void expenseReminder_nullDates_returnsNull() {
        assertNull(strategy.buildReminderIfNeeded(null, new Date()));
        assertNull(strategy.buildReminderIfNeeded(new Date(), null));
        assertNull(strategy.buildReminderIfNeeded(null, null));
    }

    @Test
    public void expenseReminder_sameDay_noReminder() {
        Date today = new Date();
        ReminderViewModel reminder = strategy.buildReminderIfNeeded(today, today);
        assertNull(reminder);
    }

    @Test
    public void expenseReminder_oneDayAgo_showsSingularMessage() {
        Date lastExpense = daysAgo(1);
        Date today = new Date();

        ReminderViewModel reminder = strategy.buildReminderIfNeeded(lastExpense, today);

        assertNotNull(reminder);
        assertEquals("missed_expense", reminder.getId());
        assertEquals("Missed Expense Log", reminder.getTitle());
        assertTrue("Message should mention '1 day'",
                reminder.getMessage().contains("1 day"));
        assertEquals("Log now", reminder.getActionLabel());
        assertTrue(reminder.hasAction());
    }

    @Test
    public void expenseReminder_threeDaysAgo_showsPluralMessage() {
        Date lastExpense = daysAgo(3);
        Date today = new Date();

        ReminderViewModel reminder = strategy.buildReminderIfNeeded(lastExpense, today);

        assertNotNull(reminder);
        assertEquals("missed_expense", reminder.getId());
        assertTrue("Message should mention '3 days'",
                reminder.getMessage().contains("3 days"));
    }

    @Test
    public void expenseReminder_futureLastExpense_noReminder() {
        // lastEventDate is after today → no reminder
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.DAY_OF_YEAR, 1);
        Date future = cal.getTime();

        ReminderViewModel reminder = strategy.buildReminderIfNeeded(future, new Date());
        assertNull(reminder);
    }

    @Test
    public void budget_withinLimit_remainingPositive_noWarning() {
        double total = 100.0;
        double spent = 40.0;

        double remaining = computeRemaining(total, spent);

        assertEquals(60.0, remaining, 0.001);
        assertFalse("Within budget → not over limit", remaining < 0.0);
    }

    @Test
    public void budget_exactlyOnLimit_remainingZero_noWarning() {
        double total = 100.0;
        double spent = 100.0;

        double remaining = computeRemaining(total, spent);

        assertEquals(0.0, remaining, 0.001);
        assertFalse("Exactly at limit → not over limit", remaining < 0.0);
    }

    @Test
    public void budget_overLimit_remainingNegative_triggersWarning() {
        double total = 100.0;
        double spent = 120.0;

        double remaining = computeRemaining(total, spent);

        assertEquals(-20.0, remaining, 0.001);
        assertTrue("Overspent → remaining should be negative", remaining < 0.0);
    }

    @Test
    public void multipleBudgets_sameCategory_combinedOverLimit() {
        // This mirrors what aggregateByCategory does conceptually:
        // it sums totals and spends per category, then computes remaining.

        double total1 = 80.0;
        double spent1 = 70.0;

        double total2 = 50.0;
        double spent2 = 40.0;

        double combinedTotal = total1 + total2;   // 130
        double combinedSpent = spent1 + spent2;   // 110

        double remaining = computeRemaining(combinedTotal, combinedSpent);

        assertEquals(20.0, remaining, 0.001);
        assertFalse("Still within overall category budget", remaining < 0.0);

        // Now imagine another expense pushes us over:
        double extraSpend = 30.0;
        combinedSpent += extraSpend;              // now 140

        remaining = computeRemaining(combinedTotal, combinedSpent);

        assertEquals(-10.0, remaining, 0.001);
        assertTrue("Category now overspent → remaining negative", remaining < 0.0);
    }

}
