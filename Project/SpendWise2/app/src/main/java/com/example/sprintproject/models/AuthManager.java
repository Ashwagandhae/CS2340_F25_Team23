package com.example.sprintproject.models;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class AuthManager {

          private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseDatabase database = FirebaseDatabase.getInstance();

    public void createUser(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        User user = new User(email, password);
                        database.getReference("Users")
                                .child(mAuth.getCurrentUser().getUid())
                                .setValue(user)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        callback.onSuccess();
                                    } else {
                                        callback.onFailure("DatabaseError");
                                    }
                                });
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                        callback.onFailure(error);
                    }
                });
    }

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }
}