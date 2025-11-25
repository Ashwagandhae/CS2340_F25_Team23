package com.example.sprintproject.models;

import android.content.Context;


public interface Notifiable {
    NotificationData toNotificationData(Context ctx);
}
