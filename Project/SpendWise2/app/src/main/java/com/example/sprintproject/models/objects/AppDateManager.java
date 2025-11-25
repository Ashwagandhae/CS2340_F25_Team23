package com.example.sprintproject.models.objects;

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

    public static void setTestOverrideDate(Date date) {
        testOverrideDate = date;
    }

    public static void clearTestOverrideDate() {
        testOverrideDate = null;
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

        Date anchorDate = getSelectedDate();
        cal.setTime(anchorDate);

        if (frequency == Budget.Frequency.MONTHLY) {

            cal.set(Calendar.DAY_OF_MONTH, 1);
        }

        return cal.getTime();
    }

    /**
     * Represents a Savings Circle group/goal.
     */
    public static class Group {
        private String groupName;
        private String id;
        private String creatorEmail;
        private String challengeTitle;
        private double goalAmount;
        private String frequency; // WEEKLY or MONTHLY
        private String notes;
        private Date createdAt;

        public Group() {
        }

        public Group(String groupName, String challengeTitle, double goalAmount, String frequency,
                     String notes) {
            this.groupName = groupName;
            this.challengeTitle = challengeTitle;
            this.goalAmount = goalAmount;
            this.frequency = frequency;
            this.notes = notes;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getGroupName() {
            return groupName;
        }

        public void setGroupName(String groupName) {
            this.groupName = groupName;
        }

        public String getCreatorEmail() {
            return creatorEmail;
        }

        public void setCreatorEmail(String creatorEmail) {
            this.creatorEmail = creatorEmail;
        }

        public String getChallengeTitle() {
            return challengeTitle;
        }

        public void setChallengeTitle(String challengeTitle) {
            this.challengeTitle = challengeTitle;
        }

        public double getGoalAmount() {
            return goalAmount;
        }

        public void setGoalAmount(double goalAmount) {
            this.goalAmount = goalAmount;
        }

        public String getFrequency() {
            return frequency;
        }

        public void setFrequency(String frequency) {
            this.frequency = frequency;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public Date getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(Date createdAt) {
            this.createdAt = createdAt;
        }
    }
}
