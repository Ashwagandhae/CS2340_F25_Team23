package com.example.sprintproject.repository;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.*;

public class FirestoreRepository {
    private static volatile FirestoreRepository INSTANCE;

    private final FirebaseFirestore db;

    private FirestoreRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static FirestoreRepository getInstance() {
        if (INSTANCE == null) {
            synchronized (FirestoreRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new FirestoreRepository();
                }
            }
        }
        return INSTANCE;
    }
}


