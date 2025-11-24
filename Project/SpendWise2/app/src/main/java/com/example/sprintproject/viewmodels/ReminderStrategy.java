package com.example.sprintproject.viewmodels;

import java.util.Date;

public interface ReminderStrategy {

    ReminderViewModel buildReminderIfNeeded(Date lastEventDate, Date today);
}
