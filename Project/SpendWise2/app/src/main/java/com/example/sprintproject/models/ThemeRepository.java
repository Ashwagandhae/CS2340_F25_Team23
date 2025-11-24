package com.example.sprintproject.models;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ThemeRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // fetch user preferences document once
    public Task<DocumentSnapshot> fetchUserPrefs(String uid) {
        DocumentReference doc = db.collection("users").document(uid);
        return doc.get();
    }

    // save only the theme boolean to user's doc
    public Task<Void> saveUserTheme(String uid, boolean lightSelected) {
        DocumentReference doc = db.collection("users").document(uid);
        Map<String, Object> data = new HashMap<>();
        data.put("pref_light_theme", lightSelected);
        return doc.set(data, com.google.firebase.firestore.SetOptions.merge());
    }
}
