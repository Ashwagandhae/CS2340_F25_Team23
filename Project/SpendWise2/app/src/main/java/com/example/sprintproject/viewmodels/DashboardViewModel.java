package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.objects.AppDateManager;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Date;

public class DashboardViewModel extends ViewModel {
    private AppDateManager dateManager = AppDateManager.getInstance();
    private final MutableLiveData<Boolean> logoutEvent = new MutableLiveData<>();


    public void setDate(Date date) {
        dateManager.setDate(date);
    }

    public LiveData<Boolean> getLogoutEvent() {
        return logoutEvent;
    }

    public void logout() {
        FirebaseAuth.getInstance().signOut();
        logoutEvent.setValue(true);
    }

}