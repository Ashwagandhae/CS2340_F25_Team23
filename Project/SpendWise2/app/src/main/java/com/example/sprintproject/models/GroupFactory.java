package com.example.sprintproject.models;

import com.example.sprintproject.objects.AppDateManager;

public class GroupFactory {
    private final AppDateManager dateManager;

    public GroupFactory() {
        this.dateManager = AppDateManager.getInstance();
    }

    public Group create(String groupName, String challengeTitle, double goalAmount,
                        String frequency, String notes) {
        Group g = new Group(groupName, challengeTitle, goalAmount, frequency, notes);
        if (dateManager != null) {
            g.setCreatedAt(dateManager.getSelectedDate());
        }
        return g;
    }
}
