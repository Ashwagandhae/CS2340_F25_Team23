package com.example.sprintproject.viewmodels;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.LoginModel;
import com.google.firebase.auth.FirebaseUser;

public class LoginViewModel extends ViewModel {

    private final MutableLiveData<Boolean> loginFailedLiveData;
    private final LoginModel loginModel;
    private final MutableLiveData<FirebaseUser> userMutableLiveData;
    
    public LoginViewModel() {
        // super((Closeable) application);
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
