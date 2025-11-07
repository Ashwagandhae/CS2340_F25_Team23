package com.example.sprintproject.models;

import com.example.sprintproject.objects.AppDateManager;

import java.util.Date;

/**
 * Represents a Savings Circle group/goal.
 */
public class Group {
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Group(String groupName, String challengeTitle, double goalAmount, String frequency,
                 String notes) {
        this.groupName = groupName;
        this.challengeTitle = challengeTitle;
        this.goalAmount = goalAmount;
        this.frequency = frequency;
        this.notes = notes;
        this.createdAt = AppDateManager.getInstance().getSelectedDate();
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
