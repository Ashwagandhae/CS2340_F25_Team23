package com.example.sprintproject.models;

import android.content.Context;


public class NotificationWrapper implements Notifiable {
    private final NotificationData data;

    public NotificationWrapper(NotificationData data) {
        this.data = data;
    }

    @Override
    public NotificationData toNotificationData(Context ctx) {
        return data;
    }
}
