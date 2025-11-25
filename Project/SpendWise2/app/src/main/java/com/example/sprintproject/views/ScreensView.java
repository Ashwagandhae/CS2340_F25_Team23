package com.example.sprintproject.views;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.ChatbotViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ScreensView extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Apply saved theme preference before inflating UI to avoid recreate loops
        try {
            android.content.SharedPreferences prefs = getApplicationContext()
                .getSharedPreferences("spendwise_prefs", MODE_PRIVATE);
            boolean light = prefs.getBoolean("pref_light_theme", true); // default to light
            int desiredMode = light
                ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;
            int currentMode = androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode();
            if (currentMode != desiredMode) {
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(desiredMode);
            }
        } catch (Exception ignored) {
        }

        setContentView(R.layout.activity_screens_view);

        ChatbotViewModel vm = new ViewModelProvider(this).get(ChatbotViewModel.class);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            vm.setUserId(user.getUid());
        }

        // Load user's theme preference from remote (if logged in) and apply when
        // available.
        try {
            com.example.sprintproject.viewmodels.ThemeViewModel themeVm =
                new ViewModelProvider(this)
                    .get(com.example.sprintproject.viewmodels.ThemeViewModel.class);
            if (user != null) {
                themeVm.loadThemeFromRemote(user.getUid());
            }
            themeVm.getThemeLiveData().observe(this, light -> {
                if (light == null) {
                    return;
                }
                int desiredMode = light
                    ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                    : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;
                int currentMode = androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode();
                if (currentMode != desiredMode) {
                    androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(desiredMode);
                }
            });
        } catch (Exception ignored) {
            Log.println(Log.WARN, "theme pref", "ignored theme pref exception");
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        getSupportFragmentManager().beginTransaction()
            .replace(R.id.nav_host_fragment, new DashboardView())
            .commit();

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();
            Fragment selectedFragment;

            if (id == R.id.nav_dashboard) {
                selectedFragment = new DashboardView();
            } else if (id == R.id.nav_expense_log) {
                selectedFragment = new ExpenseLogView();
            } else if (id == R.id.nav_budgets) {
                selectedFragment = new BudgetsView();
            } else if (id == R.id.nav_savings_circles) {
                selectedFragment = new SavingsCirclesView();
            } else if (id == R.id.nav_chatbot) {
                selectedFragment = new ChatbotView();
            } else {
                selectedFragment = null;
            }
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment, selectedFragment)
                    .commit();
            }
            return true;
        });
    }

}
