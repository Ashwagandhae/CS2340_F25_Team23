package com.example.sprintproject.models;

import com.example.sprintproject.models.objects.AppDateManager;

public class GroupFactory {
    private final AppDateManager dateManager;

    public GroupFactory() {
        this.dateManager = AppDateManager.getInstance();
    }

    public AppDateManager.Group create(String groupName, String challengeTitle, double goalAmount,
                                       String frequency, String notes) {
        AppDateManager.Group g =
            new AppDateManager.Group(groupName, challengeTitle, goalAmount, frequency, notes);
        if (dateManager != null) {
            g.setCreatedAt(dateManager.getSelectedDate());
        }
        return g;
    }
}
