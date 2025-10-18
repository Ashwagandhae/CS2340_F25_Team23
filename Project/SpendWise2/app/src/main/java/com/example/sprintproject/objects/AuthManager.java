package com.example.sprintproject.objects;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthManager {

    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    public void createUser(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        User user = new User(email, password);
                        String uid = mAuth.getCurrentUser().getUid();

                        database.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        callback.onSuccess();
                                    } else {
                                        callback.onFailure("DatabaseError");
                                    }
                                });
                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error";
                        callback.onFailure(error);
                    }
                });
    }

    public interface AuthCallback {
        void onSuccess();

        void onFailure(String errorMessage);
    }
}