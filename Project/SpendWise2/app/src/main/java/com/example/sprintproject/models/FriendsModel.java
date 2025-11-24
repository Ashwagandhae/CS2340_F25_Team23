package com.example.sprintproject.models;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FriendsModel {

    private final FirebaseUser user;
    private final FirebaseFirestore db;

    public FriendsModel() {
        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();
    }

    private String uid() { return user.getUid(); }

    /** Search user by email to add as friend */
    public void searchByEmail(String email, MutableLiveData<String> foundUid) {
        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        foundUid.setValue(null);
                    } else {
                        foundUid.setValue(snap.getDocuments().get(0).getId());
                    }
                })
                .addOnFailureListener(e -> foundUid.setValue(null));
    }

    /** Add friend (mutual) */
    public void addFriend(String friendUid, String friendEmail, MutableLiveData<Boolean> status) {

        Map<String, Object> entry = new HashMap<>();
        entry.put("email", friendEmail);
        entry.put("addedAt", System.currentTimeMillis());

        // Write to this user's friend list
        db.collection("users").document(uid())
                .collection("friends").document(friendUid)
                .set(entry)
                .addOnSuccessListener(a -> {

                    // Write to friend's friend list
                    Map<String, Object> reverse = new HashMap<>();
                    reverse.put("email", user.getEmail());
                    reverse.put("addedAt", System.currentTimeMillis());

                    db.collection("users").document(friendUid)
                            .collection("friends").document(uid())
                            .set(reverse)
                            .addOnSuccessListener(b -> status.setValue(true))
                            .addOnFailureListener(e -> status.setValue(false));

                })
                .addOnFailureListener(e -> status.setValue(false));
    }

    /** Remove friend (mutual delete) */
    public void removeFriend(String friendUid, MutableLiveData<Boolean> status) {

        db.collection("users").document(uid())
                .collection("friends").document(friendUid)
                .delete()
                .addOnSuccessListener(a -> {

                    db.collection("users").document(friendUid)
                            .collection("friends").document(uid())
                            .delete()
                            .addOnSuccessListener(b -> status.setValue(true))
                            .addOnFailureListener(e -> status.setValue(false));

                })
                .addOnFailureListener(e -> status.setValue(false));
    }

    public void observeFriends(MutableLiveData<List<Map<String, Object>>> friendsLive) {

        db.collection("users").document(uid())
                .collection("friends")
                .addSnapshotListener((snap, err) -> {
                    if (snap == null || err != null) {
                        friendsLive.setValue(null);
                        return;
                    }

                    List<Map<String, Object>> list = new ArrayList<>();

                    for (com.google.firebase.firestore.DocumentSnapshot doc : snap.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        data.put("uid", doc.getId());
                        list.add(data);
                    }

                    friendsLive.setValue(list);
                });

    }
}
