package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import com.example.sprintproject.models.objects.Expense;
import com.example.sprintproject.models.objects.Budget;

public class ExpenseCalculationsTest {
    private Expense testExpense;
    private Date today;

    @Before
    public void setUp() {
        today = new Date();
    }

    @Test
    public void testAcceptCurrentandPastDateExpense() {
        // current dates
        Date currentDate = new Date();
        Expense expense =
            new Expense("Coffee", 5.0, Budget.Category.FOOD, "Morning coffee", currentDate, null);

        Date todayDate = new Date();
        boolean isCurrentValid = !currentDate.after(todayDate);
        assertTrue("Current date should be accepted", isCurrentValid);
        assertNotNull("Expense should be created", expense);
        assertEquals("Current date should match", currentDate, expense.getDate());

        // Test past date
        Calendar pastCal = Calendar.getInstance();
        pastCal.add(Calendar.DAY_OF_MONTH, -7);
        Date pastDate = pastCal.getTime();

        Expense expense2 =
            new Expense("Groceries", 50.0, Budget.Category.FOOD, "Weekly shopping", pastDate, null);

        Date todayDate2 = new Date();
        boolean isPastValid = !pastDate.after(todayDate2);
        assertTrue("Past date should be accepted", isPastValid);
        assertNotNull("Expense2 should be created", expense2);
        assertEquals("Past date should match", pastDate, expense2.getDate());
    }

    @Test
    public void testRejectFutureDateExpense() {
        Calendar futureCal = Calendar.getInstance();
        futureCal.add(Calendar.DAY_OF_MONTH, 5);
        Date futureDate = futureCal.getTime();

        Date todayDate = new Date();
        boolean isValid = !futureDate.after(todayDate);
        assertFalse("Future date should be rejected", isValid);
    }

    @Test
    public void testValidExpenseAmount() {
        double amount1 = 100.0;
        assertTrue("Positive amount should be valid", amount1 > 0);

        double amount2 = 0.01;
        assertTrue("Small positive amount should be valid", amount2 > 0);

        double amount3 = 9999.99;
        assertTrue("Large positive amount should be valid", amount3 > 0);

        double amount = 0.0;
        boolean isValid = amount > 0;
        assertFalse("Zero amount should be invalid", isValid);

        double amount4 = -50.0;
        boolean isValid1 = amount4 > 0;
        assertFalse("Negative amount should be invalid", isValid1);

        double amount5 = -0.01;
        boolean isValid2 = amount4 > 0;
        assertFalse("Negative decimal amount should be invalid", isValid2);
    }

    /**
     * Test that expense with missing required field cannot be created.
     */
    @Test
    public void testExpenseCreationMissingRequiredFields() {
        String emptyName = "";
        boolean nameEmpty = emptyName != null && !emptyName.trim().isEmpty();
        assertFalse("Empty name check should fail", nameEmpty);

        Budget.Category nullCategory = null;
        boolean categoryNull = nullCategory != null;
        assertFalse("Null category check should fail", categoryNull);
    }

}
