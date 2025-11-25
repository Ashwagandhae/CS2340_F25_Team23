package com.example.sprintproject;

import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.models.objects.Budget;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class BudgetUnitTest {

    private Date today;
    private Date oneWeekAgo;
    private Date oneMonthAgo;

    @Before
    public void setup() {
        today = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(today);

        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, -6);
        oneWeekAgo = cal.getTime();

        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, -29);
        oneMonthAgo = cal.getTime();

        AppDateManager.setTestOverrideDate(today);
    }

    @After
    public void teardown() {
        AppDateManager.clearTestOverrideDate();
    }

    @Test
    public void testIsActiveWeekly() {
        Budget budget = new Budget("Test", 100.0, "Food", "Weekly", oneWeekAgo);
        assertTrue("Expected weekly budget to be active", budget.isActive());
    }

    @Test
    public void testIsActiveMonthly() {
        Budget budget = new Budget("Test", 100.0, "Food", "Monthly", oneMonthAgo);
        assertTrue("Expected monthly budget to be active", budget.isActive());
    }

    @Test
    public void testIsInactiveMonthly() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, -31);
        Date oldDate = cal.getTime();

        Budget budget = new Budget("Test", 100.0, "Food", "Monthly", oldDate);
        assertFalse("Expected monthly budget to be inactive", budget.isActive());
    }
}