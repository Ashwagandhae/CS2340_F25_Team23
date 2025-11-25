package com.example.sprintproject.viewmodels;

import android.graphics.Bitmap;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.ProfileModel;

public class ProfileViewModel extends ViewModel {

    private final ProfileModel model;

    private final MutableLiveData<String> email = new MutableLiveData<>();
    private final MutableLiveData<Integer> expenseCount = new MutableLiveData<>();
    private final MutableLiveData<Integer> budgetCount = new MutableLiveData<>();
    private final MutableLiveData<Bitmap> profileImage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> uploadStatus = new MutableLiveData<>();

    public ProfileViewModel() {
        model = new ProfileModel();
    }

    public LiveData<String> getEmail() {
        return email;
    }

    public LiveData<Integer> getExpenseCount() {
        return expenseCount;
    }

    public LiveData<Integer> getBudgetCount() {
        return budgetCount;
    }

    public LiveData<Bitmap> getProfileImage() {
        return profileImage;
    }

    public LiveData<Boolean> getUploadStatus() {
        return uploadStatus;
    }

    public void loadUserData() {
        model.loadEmail(email);
        model.loadExpenseCount(expenseCount);
        model.loadBudgetCount(budgetCount);
        model.loadProfileImage(profileImage);
    }

    public void uploadImage(Bitmap bitmap) {
        model.uploadProfileImage(bitmap, uploadStatus);
    }
}
