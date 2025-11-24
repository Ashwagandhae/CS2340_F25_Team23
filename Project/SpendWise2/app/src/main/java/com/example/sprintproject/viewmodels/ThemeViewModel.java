package com.example.sprintproject.viewmodels;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprintproject.models.ThemeRepository;
import com.google.firebase.firestore.DocumentSnapshot;

public class ThemeViewModel extends AndroidViewModel {
    private final ThemeRepository repo;
    private final MutableLiveData<Boolean> themeLiveData = new MutableLiveData<>();
    private final SharedPreferences prefs;
    private static final String PREFS_NAME = "spendwise_prefs";
    private static final String KEY_LIGHT = "pref_light_theme";

    public ThemeViewModel(@NonNull Application application) {
        super(application);
        repo = new ThemeRepository();
        prefs = application.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        // Initialize from local preference as immediate fallback
        boolean local = prefs.getBoolean(KEY_LIGHT, true);
        themeLiveData.setValue(local);
    }

    public LiveData<Boolean> getThemeLiveData() {
        return themeLiveData;
    }

    // Load theme from Firestore once and update both LiveData and local prefs
    public void loadThemeFromRemote(String uid) {
        if (uid == null)
            return;
        repo.fetchUserPrefs(uid).addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot != null && documentSnapshot.exists()) {
                Boolean light = documentSnapshot.getBoolean(KEY_LIGHT);
                if (light != null) {
                    themeLiveData.postValue(light);
                    prefs.edit().putBoolean(KEY_LIGHT, light).apply();
                }
            }
        }).addOnFailureListener(e -> {
            // ignore - keep local preference
        });
    }

    // Save preference locally and remotely (if uid provided)
    public void saveTheme(String uid, boolean lightSelected) {
        prefs.edit().putBoolean(KEY_LIGHT, lightSelected).apply();
        themeLiveData.setValue(lightSelected);
        if (uid != null) {
            repo.saveUserTheme(uid, lightSelected).addOnFailureListener(e -> {
                // ignore failure; local preference kept
            });
        }
    }

    // Reset local preference to default (light)
    public void resetLocalPreference() {
        prefs.edit().putBoolean(KEY_LIGHT, true).apply();
        themeLiveData.setValue(true);
    }
}
