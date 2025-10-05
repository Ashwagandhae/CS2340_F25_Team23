package com.example.sprintproject.models;

import android.app.Application;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginModel {
    //private Application application;
    private FirebaseAuth mAuth;
    private MutableLiveData<FirebaseUser> userMutableLiveData;
    private final MutableLiveData<Boolean> loginFailedLiveData;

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
                .addOnCompleteListener( (Task<AuthResult> task) -> {

                        if (task.isSuccessful()) {
                            userMutableLiveData.postValue(mAuth.getCurrentUser());
//                          FirebaseUser user = mAuth.getCurrentUser();
//                          UpdateUI(user);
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
//    public void logout() {
//        mAuth.signOut();
//    }
}
