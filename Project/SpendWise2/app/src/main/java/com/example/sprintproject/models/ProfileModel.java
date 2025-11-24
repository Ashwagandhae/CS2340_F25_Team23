package com.example.sprintproject.models;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;

public class ProfileModel {

    private final FirebaseUser user;
    private final FirebaseFirestore db;

    public ProfileModel() {
        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();
    }

    /** Load email */
    public void loadEmail(MutableLiveData<String> emailLiveData) {
        if (user != null) {
            emailLiveData.setValue(user.getEmail());
        }
    }

    /** Load expense count */
    public void loadExpenseCount(MutableLiveData<Integer> expenseCount) {
        db.collection("users")
                .document(user.getUid())
                .collection("expenses")
                .get()
                .addOnSuccessListener(snap -> expenseCount.setValue(snap.size()))
                .addOnFailureListener(e -> expenseCount.setValue(0));
    }

    /** Load budget count */
    public void loadBudgetCount(MutableLiveData<Integer> budgetCount) {
        db.collection("users")
                .document(user.getUid())
                .collection("budgets")
                .get()
                .addOnSuccessListener(snap -> budgetCount.setValue(snap.size()))
                .addOnFailureListener(e -> budgetCount.setValue(0));
    }

    /** Load Base64 profile picture from Firestore */
    public void loadProfileImage(MutableLiveData<Bitmap> imageLiveData) {
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    String encoded = doc.getString("profilePicBase64");
                    if (encoded != null) {
                        byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
                        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                        imageLiveData.setValue(bitmap);
                    } else {
                        imageLiveData.setValue(null);
                    }
                })
                .addOnFailureListener(e -> imageLiveData.setValue(null));
    }

    /** Save Base64 profile picture in Firestore */
    public void uploadProfileImage(Bitmap bitmap, MutableLiveData<Boolean> uploadStatus) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        String encoded = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

        db.collection("users")
                .document(user.getUid())
                .update("profilePicBase64", encoded)
                .addOnSuccessListener(a -> uploadStatus.setValue(true))
                .addOnFailureListener(e -> uploadStatus.setValue(false));
    }
}
