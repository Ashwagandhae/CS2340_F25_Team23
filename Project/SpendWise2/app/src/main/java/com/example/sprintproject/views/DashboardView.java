package com.example.sprintproject.views;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.DatePicker;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.DashboardViewModel;

import java.util.Calendar;
import java.util.Date;

import android.content.Intent;
import android.widget.Button;


public class DashboardView extends Fragment {
    private DashboardViewModel viewModel;
    private Calendar currentDate;
    private ImageButton calendarBtn;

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