package com.example.sprintproject.viewmodels;


import java.util.Calendar;
import java.util.Date;

public class ExpenseReminderStrategy implements ReminderStrategy{
    private static final String REMINDER_ID = "missed_expense";

    @Override
    public ReminderViewModel buildReminderIfNeeded(Date lastEventDate, Date today) {
        if (lastEventDate == null || today == null) {
            return null;
        }

        Date lastTrunc = truncateToDay(lastEventDate);
        Date todayTrunc = truncateToDay(today);

        long daysDiff = daysBetween(lastTrunc, todayTrunc);
        if (daysDiff <= 0) {
            // User logged today (or weird future timestamp) → no reminder.
            return null;
        }

        String title = "Missed Expense Log";
        String message;
        if (daysDiff == 1) {
            message = "It's been 1 day since your last expense log.";
        } else {
            message = "It's been " + daysDiff + " days since your last expense log.";
        }

        return new ReminderViewModel(
                REMINDER_ID,
                title,
                message,
                "Log now",
                true
        );
    }

    private Date truncateToDay(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private long daysBetween(Date earlier, Date later) {
        long diffMillis = later.getTime() - earlier.getTime();
        long millisPerDay = 24L * 60 * 60 * 1000;
        return diffMillis / millisPerDay;
    }

}
