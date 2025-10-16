package com.example.sprintproject.models;

import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginModel {
    private final MutableLiveData<Boolean> loginFailedLiveData;
    //private Application application;
    private final FirebaseAuth mAuth;
    private final MutableLiveData<FirebaseUser> userMutableLiveData;

    public LoginModel() {
        // this.application = application;
        userMutableLiveData = new MutableLiveData<>();
        mAuth = FirebaseAuth.getInstance();
        loginFailedLiveData = new MutableLiveData<>();
    }

    public String currentUser() {
        FirebaseUser user = mAuth.getCurrentUser();
        return (user != null) ? user.getUid() : null;
    }

    public void userlogin(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener((Task<AuthResult> task) -> {

                if (task.isSuccessful()) {
                    userMutableLiveData.postValue(mAuth.getCurrentUser());

                } else {
                    loginFailedLiveData.postValue(true);
                }
            });
    }

    public MutableLiveData<FirebaseUser> getUserMutableLiveData() {
        return userMutableLiveData;
    }

    public MutableLiveData<Boolean> getLoginFailedLiveData() { // <— getter
        return loginFailedLiveData;
    }
}
