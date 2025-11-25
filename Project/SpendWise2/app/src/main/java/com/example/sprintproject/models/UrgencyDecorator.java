package com.example.sprintproject.models;

import android.content.Context;

public class UrgencyDecorator extends NotificationDecorator {
    public UrgencyDecorator(Notifiable inner) {
        super(inner);
    }

    @Override
    public NotificationData toNotificationData(Context ctx) {
        NotificationData base = super.toNotificationData(ctx);
        String newTitle = "⚠️ " + base.getTitle();
        String newMessage =
            base.getMessage() + "\n\nThis is important — please review your budget.";
        return new NotificationData(base.getId(), newTitle, newMessage, base.getType(),
            base.getActionLabel(),
            base.getActionCallback());
    }
}
