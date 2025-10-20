package com.example.sprintproject.views;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.DatePicker;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.viewmodels.DashboardViewModel;

import java.util.Calendar;
import java.util.Date;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

import android.content.Intent;
import android.widget.Button;

public class DashboardView extends Fragment {
    private DashboardViewModel viewModel;
    private Calendar currentDate;
    private ImageButton calendarBtn;
    private TextView totalBudgetText;
    private TextView[] categorySpentTexts;
    private TextView[] categoryRemainingTexts;

    public DashboardView() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dashboard_fragment, container, false);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        // Initialize calendar with current date
        currentDate = Calendar.getInstance();

        // Find the calendar button
        calendarBtn = view.findViewById(R.id.dateSelector);

        // Set up click listener for the calendar button
        calendarBtn.setOnClickListener(v -> showDatePicker());

        // Initialize views
        totalBudgetText = view.findViewById(R.id.totalBudgetText);
        initializeCategoryViews(view);

        // Observe dashboard data
        viewModel.getTotalBudget().observe(getViewLifecycleOwner(), this::updateTotalBudget);
        viewModel.getSpentByCategory().observe(getViewLifecycleOwner(), this::updateSpentByCategory);
        viewModel.getRemainingByCategory().observe(getViewLifecycleOwner(), this::updateRemainingByCategory);

        // Load dashboard data
        viewModel.loadDashboardData();

        // LOGOUT BUTTON
        DashboardViewModel viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        Button logOutButton = view.findViewById(R.id.logOutButton);

        // Observe logout event
        viewModel.getLogoutEvent().observe(getViewLifecycleOwner(), loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                Intent intent = new Intent(requireActivity(), LoginView.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        // Button click triggers logout in ViewModel
        logOutButton.setOnClickListener(v -> viewModel.logout());
    }

    private void initializeCategoryViews(View view) {
        // Initialize arrays for category text views
        // You'll need to add these TextViews to your layout XML
        categorySpentTexts = new TextView[] {
            view.findViewById(R.id.foodSpentText),
            view.findViewById(R.id.transportationSpentText),
            view.findViewById(R.id.entertainmentSpentText),
            view.findViewById(R.id.utilitiesSpentText),
            view.findViewById(R.id.otherSpentText)
        };

        categoryRemainingTexts = new TextView[] {
            view.findViewById(R.id.foodRemainingText),
            view.findViewById(R.id.transportationRemainingText),
            view.findViewById(R.id.entertainmentRemainingText),
            view.findViewById(R.id.utilitiesRemainingText),
            view.findViewById(R.id.otherRemainingText)
        };
    }

    private void updateTotalBudget(Double total) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        totalBudgetText.setText(format.format(total));
    }

    private void updateSpentByCategory(Map<Budget.Category, Double> spentMap) {
        Budget.Category[] categories = Budget.Category.values();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        
        for (int i = 0; i < categories.length; i++) {
            Double spent = spentMap.get(categories[i]);
            if (spent != null && categorySpentTexts[i] != null) {
                String spentText = "Spent: " + format.format(spent);
                categorySpentTexts[i].setText(spentText);
                
                // Set color based on amount
                if (spent > 0) {
                    categorySpentTexts[i].setTextColor(getResources().getColor(R.color.colorExpense));
                }
            }
        }
    }

    private void updateRemainingByCategory(Map<Budget.Category, Double> remainingMap) {
        Budget.Category[] categories = Budget.Category.values();
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        
        for (int i = 0; i < categories.length; i++) {
            Double remaining = remainingMap.get(categories[i]);
            if (remaining != null && categoryRemainingTexts[i] != null) {
                String remainingText = "Remaining: " + format.format(remaining);
                categoryRemainingTexts[i].setText(remainingText);
                
                // Set color based on amount
                if (remaining < 0) {
                    categoryRemainingTexts[i].setTextColor(getResources().getColor(R.color.colorNegative));
                } else {
                    categoryRemainingTexts[i].setTextColor(getResources().getColor(R.color.colorPositive));
                }
            }
        }
    }

    private void showDatePicker() {
        // Get current date values
        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH);
        int day = currentDate.get(Calendar.DAY_OF_MONTH);

        // Create and show DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear,
                                          int selectedMonth, int selectedDay) {
                        // Update the calendar with selected date
                        currentDate.set(Calendar.YEAR, selectedYear);
                        currentDate.set(Calendar.MONTH, selectedMonth);
                        currentDate.set(Calendar.DAY_OF_MONTH, selectedDay);

                        // Convert Calendar to Date and update AppDateManager
                        Date selectedDate = currentDate.getTime();
                        viewModel.setDate(selectedDate);

                        // Optional: Show a toast or update UI to confirm selection
                        // Toast.makeText(requireContext(),
                        //     "Date selected: " + selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear,
                        //     Toast.LENGTH_SHORT).show();
                    }
                },
                year,
                month,
                day
        );

        // Optional: Set min/max dates if needed
        // datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());

        datePickerDialog.show();
    }
}