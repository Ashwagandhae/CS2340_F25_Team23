package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Locale;

public class ExpenseAmountFormattingTest {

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
}
