package com.example.sprintproject.viewmodels;

public class ReminderViewModel {
    private final String id;
    private final String title;
    private final String message;
    private final String actionLabel;
    private final boolean hasAction;

    public ReminderViewModel(String id,
                             String title,
                             String message,
                             String actionLabel,
                             boolean hasAction) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.actionLabel = actionLabel;
        this.hasAction = hasAction;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getActionLabel() {
        return actionLabel;
    }

    public boolean hasAction() {
        return hasAction;
    }
}
