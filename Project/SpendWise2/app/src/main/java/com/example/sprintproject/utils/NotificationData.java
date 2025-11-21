package com.example.sprintproject.utils;

import android.content.Context;

/**
 * Simple data holder for in-app notifications.
 */
public class NotificationData {
    public enum Type {
        MISSED_EXPENSE, BUDGET_WARNING, GENERIC
    }

    private final String id;
    private final String title;
    private final String message;
    private final Type type;
    private final String actionLabel;
    private final ActionCallback actionCallback;

    public interface ActionCallback {
        void onAction(Context context, NotificationData data);
    }

    public NotificationData(String id, String title, String message, Type type,
            String actionLabel, ActionCallback actionCallback) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.type = type;
        this.actionLabel = actionLabel;
        this.actionCallback = actionCallback;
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

    public Type getType() {
        return type;
    }

    public String getActionLabel() {
        return actionLabel;
    }

    public ActionCallback getActionCallback() {
        return actionCallback;
    }
}
