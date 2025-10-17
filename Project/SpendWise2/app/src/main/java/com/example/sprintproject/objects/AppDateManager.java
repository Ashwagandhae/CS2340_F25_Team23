package com.example.sprintproject.objects;


import android.util.Log;

import java.util.Calendar;
import java.util.Date;

public class AppDateManager {
    private volatile static AppDateManager instance;
    private Date currentDate;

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
    public Date getSelectedDate() {
        return currentDate == null ? new Date() : currentDate;
    }

    public void setDate(Date date) {
        if (date == null) {
            currentDate = new Date();
        }
        this.currentDate = date;
        Log.i("AppDateManager", "Selected date: " + date.toString());
    }
}
