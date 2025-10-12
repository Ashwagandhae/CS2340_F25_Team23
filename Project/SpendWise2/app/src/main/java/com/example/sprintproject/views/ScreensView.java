package com.example.sprintproject.views;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.sprintproject.R;
import com.example.sprintproject.repository.FirestoreRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ScreensView extends AppCompatActivity {
    private FirebaseAuth.AuthStateListener authListener;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screens_view);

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

        authListener = firebaseAuth -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();
            if (user != null) {
                FirestoreRepository.getInstance().seedIfEmpty()
                        .addOnFailureListener(e -> Log.e("Seed", "seed failed", e));
            }
        };
        FirebaseAuth.getInstance().addAuthStateListener(authListener);
    }
}
