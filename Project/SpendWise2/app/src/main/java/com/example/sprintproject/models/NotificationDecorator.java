package com.example.sprintproject.models;

import android.content.Context;


public abstract class NotificationDecorator implements Notifiable {
    protected final Notifiable inner;

    public NotificationDecorator(Notifiable inner) {
        this.inner = inner;
    }

    @Override
    public NotificationData toNotificationData(Context ctx) {
        return inner.toNotificationData(ctx);
    }
}
