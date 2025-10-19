package com.example.sprintproject.objects;


import android.util.Log;

import java.util.Calendar;
import java.util.Date;

public class AppDateManager {
    private static volatile AppDateManager instance;
    private static Date currentDate;
    private static Date testOverrideDate = null;

    private AppDateManager() {
    }

    public static AppDateManager getInstance() {
        if (instance == null) {
            synchronized (AppDateManager.class) {
                if (instance == null) {
                    instance = new AppDateManager();
                }
            }
        }
        return instance;
    }
    public Date getSelectedDate() {
        if (testOverrideDate != null) {
            return testOverrideDate;
        }
        return currentDate == null ? new Date() : currentDate;
    }

    public void setDate(Date date) {
        if (date == null) {
            currentDate = new Date();
        }
        this.currentDate = date;
        Log.i("AppDateManager", "Selected date: " + date.toString());
    }
    public Date getBudgetStartDate(Budget.Frequency frequency) {
        Calendar cal = Calendar.getInstance();

        // Use selected date as anchor
        Date anchorDate = getSelectedDate();
        cal.setTime(anchorDate);


        if (frequency == Budget.Frequency.MONTHLY) {
            // Set to first day of the month
            cal.set(Calendar.DAY_OF_MONTH, 1);
        }

        return cal.getTime();
    }

    public static void setTestOverrideDate(Date date) {
        testOverrideDate = date;
    }

    public static void clearTestOverrideDate() {
        testOverrideDate = null;
    }
}
