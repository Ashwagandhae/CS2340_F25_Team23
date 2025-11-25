package com.example.sprintproject.views;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;
import com.example.sprintproject.views.adapters.ExpenseLogAdapter;
import com.example.sprintproject.views.dialogs.ExpenseFormDialog;

public class ExpenseLogView extends Fragment {
    private ExpenseLogViewModel viewModel;
    private ExpenseLogAdapter adapter;
    private RecyclerView recyclerView;

    public ExpenseLogView() {
    }

    @Override
    public View onCreateView(
        LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.expense_log_fragment, container, false);
        Button createExpenseButton = view.findViewById(R.id.addExpenseButton);
        createExpenseButton.setOnClickListener(v -> {
            ExpenseFormDialog expenseCreateForm = new ExpenseFormDialog();
            expenseCreateForm.show(getParentFragmentManager(), "expenseCreateForm");
        });

        // RecyclerView
        recyclerView = view.findViewById(R.id.expenseLogRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExpenseLogAdapter();
        viewModel = new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);

        adapter.setOnExpenseDeleteListener(expense -> {
            viewModel.deleteExpense(expense).observe(getViewLifecycleOwner(), success -> {
                if (Boolean.TRUE.equals(success)) {
                    Toast.makeText(requireContext(), "Expense deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Failed to delete expense", Toast.LENGTH_SHORT)
                        .show();
                }
            });
        });
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);

        viewModel.getExpense().observe(getViewLifecycleOwner(), items -> {
            if (adapter != null) {
                adapter.submitList(items);

                if (items != null && !items.isEmpty() && recyclerView != null) {
                    if (!recyclerView.canScrollVertically(-1)) {
                        recyclerView.scrollToPosition(0);
                    }
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        recyclerView.setAdapter(null);
        recyclerView = null;
        adapter = null;
    }
}