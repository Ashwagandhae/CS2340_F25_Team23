package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.objects.AuthManager;

public class CreateAccountViewModel extends ViewModel {

    private final AuthManager authManager = new AuthManager();
    private final MutableLiveData<String> accountStatus = new MutableLiveData<>();

    public LiveData<String> getAccountStatus() {
        return accountStatus;
    }

    public void createAccount(String email, String password) {
        if (email.isEmpty()) {
            accountStatus.setValue("EmailEmpty");
            return;
        }

        if (password.isEmpty() || password.length() < 6) {
            accountStatus.setValue("PasswordInvalid");
            return;
        }

        authManager.createUser(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess() {
                accountStatus.setValue("Success");
            }

            @Override
            public void onFailure(String errorMessage) {
                accountStatus.setValue("AuthError:" + errorMessage);
            }
        });
    }
}
