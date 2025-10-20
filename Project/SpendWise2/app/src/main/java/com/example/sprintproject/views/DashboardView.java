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

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        currentDate = Calendar.getInstance();
        calendarBtn = view.findViewById(R.id.dateSelector);
        calendarBtn.setOnClickListener(v -> showDatePicker());



        DashboardViewModel viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        Button logOutButton = view.findViewById(R.id.logOutButton);

        viewModel.getLogoutEvent().observe(getViewLifecycleOwner(), loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                Intent intent = new Intent(requireActivity(), LoginView.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        logOutButton.setOnClickListener(v -> viewModel.logout());
    }

    private void showDatePicker() {
        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH);
        int day = currentDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear,
                                          int selectedMonth, int selectedDay) {
                        currentDate.set(Calendar.YEAR, selectedYear);
                        currentDate.set(Calendar.MONTH, selectedMonth);
                        currentDate.set(Calendar.DAY_OF_MONTH, selectedDay);

                        Date selectedDate = currentDate.getTime();
                        viewModel.setDate(selectedDate);
                    }
                },
                year,
                month,
                day
        );


        datePickerDialog.show();
    }
}