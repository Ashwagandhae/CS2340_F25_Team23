package com.example.sprintproject.views;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;

public class ExpenseLogView extends Fragment {
    private ExpenseLogViewModel viewModel;

    public ExpenseLogView() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.expense_log_fragment, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);
        Button createExpenseButton = view.findViewById(R.id.addExpenseButton);
        createExpenseButton.setOnClickListener(v -> {
            ExpenseFormDialog expenseCreateForm = new ExpenseFormDialog();
            expenseCreateForm.show(getParentFragmentManager(), "expenseCreateForm");
        });
        return view;
    }
}