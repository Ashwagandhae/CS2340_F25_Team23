package com.example.sprintproject.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.LoginModel;
import com.google.firebase.auth.FirebaseUser;




public class LoginViewModel extends ViewModel {

    private LoginModel loginModel;
    private MutableLiveData<FirebaseUser> userMutableLiveData;
    private final MutableLiveData<Boolean> loginFailedLiveData;


    public LoginViewModel() {
        //super((Closeable) application);
        loginModel = new LoginModel();
        userMutableLiveData = loginModel.getUserMutableLiveData();
        loginFailedLiveData = loginModel.getLoginFailedLiveData();
    }

    public void login(String email, String password) {
        loginModel.userlogin(email, password);
    }

    public MutableLiveData<FirebaseUser> getUserMutableLiveData() {
        return userMutableLiveData;
    }
    public MutableLiveData<Boolean> getLoginFailedLiveData() { // <— new
        return loginFailedLiveData;
    }
}
