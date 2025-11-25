package com.example.sprintproject;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.models.objects.Budget;
import com.example.sprintproject.models.objects.Expense;

import org.junit.Test;

import java.util.Date;
import java.util.Locale;

public class ExpenseCreateAndGetterSetterTest {

    private static String fmt(double amount) {
        return String.format(Locale.US, "$%.2f", amount);
    }

    @Test
    public void format_twoDecimals_andRounding() {
        assertEquals("$0.00", fmt(0));
        assertEquals("$12.50", fmt(12.5));
        assertEquals("$12.35", fmt(12.345));
        assertEquals("$12.34", fmt(12.344));
        assertEquals("$9999.99", fmt(9999.99));
    }

    @Test
    public void testExpenseCreated() {
        Date currentDate = new Date();
        Expense expense =
            new Expense("Coffee", 5.0, Budget.Category.FOOD, "Morning coffee", currentDate, null);

        assertNotNull("Expense should not be null", expense);
        assertEquals("Current date should match", currentDate, expense.getDate());
        assertEquals("Current name should match", "Coffee", expense.getName());
        assertEquals("Current category should match", Budget.Category.FOOD, expense.getCategory());
        assertEquals("Current amount should match", 5.0, expense.getAmount(), 1e-6);
        assertEquals("Current note should match", "Morning coffee", expense.getNote());
        assertEquals("Budget ref should match", null, expense.getBudgetRef());
    }

    @Test
    public void testExpenseSetters_thenGetters() {
        Date d = new Date();
        Expense e = new Expense();
        e.setName("Groceries");
        e.setAmount(120.75);
        e.setCategory(Budget.Category.FOOD);
        e.setNote("Weekly shopping");
        e.setDate(d);
        e.setBudgetRef("BUDGET_123");

        assertEquals("Groceries", e.getName());
        assertEquals(120.75, e.getAmount(), 1e-6);
        assertEquals(Budget.Category.FOOD, e.getCategory());
        assertEquals("Weekly shopping", e.getNote());
        assertEquals(d, e.getDate());
        assertEquals("BUDGET_123", e.getBudgetRef());
    }
}
