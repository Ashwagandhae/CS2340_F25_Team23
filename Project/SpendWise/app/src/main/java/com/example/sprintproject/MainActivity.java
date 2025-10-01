package com.example.sprintproject;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.sprintproject.views.BudgetsView;
import com.example.sprintproject.views.ChatbotView;
import com.example.sprintproject.views.DashboardView;
import com.example.sprintproject.views.ExpenseLogView;
import com.example.sprintproject.views.SavingsCirclesView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Set default fragment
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
